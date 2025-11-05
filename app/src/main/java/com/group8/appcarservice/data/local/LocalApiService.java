package com.group8.appcarservice.data.local;

import android.content.Context;
import android.text.TextUtils;

import com.group8.appcarservice.data.local.db.AppDatabase;
import com.group8.appcarservice.data.local.db.entity.BookingEntity;
import com.group8.appcarservice.data.local.db.entity.CarEntity;
import com.group8.appcarservice.data.local.db.entity.ConversationEntity;
import com.group8.appcarservice.data.local.db.entity.MessageEntity;
import com.group8.appcarservice.data.local.db.entity.PostEntity;
import com.group8.appcarservice.data.local.db.entity.ReviewEntity;
import com.group8.appcarservice.data.local.db.entity.UserEntity;
import com.group8.appcarservice.data.local.db.projection.BookingDetail;
import com.group8.appcarservice.data.local.db.projection.CarWithOwner;
import com.group8.appcarservice.data.local.network.ImmediateCall;
import com.group8.appcarservice.data.remote.ApiService;
import com.group8.appcarservice.model.ApiResponse;
import com.group8.appcarservice.model.request.AddCarRequest;
import com.group8.appcarservice.model.request.BookingPreviewRequest;
import com.group8.appcarservice.model.request.EditCarRequest;
import com.group8.appcarservice.model.request.EditProfileRequest;
import com.group8.appcarservice.model.request.ForgotPasswordRequest;
import com.group8.appcarservice.model.request.LoginRequest;
import com.group8.appcarservice.model.request.MessageRequest;
import com.group8.appcarservice.model.request.PostRequest;
import com.group8.appcarservice.model.request.RegisterRequest;
import com.group8.appcarservice.model.request.ResetPasswordRequest;
import com.group8.appcarservice.model.request.ReviewRequest;
import com.group8.appcarservice.model.request.SearchCarRequest;
import com.group8.appcarservice.model.request.UpdateStatusRequest;
import com.group8.appcarservice.model.request.VerifyOtpRequest;
import com.group8.appcarservice.model.response.BookingDetailResponse;
import com.group8.appcarservice.model.response.BookingHistoryResponse;
import com.group8.appcarservice.model.response.BookingPreviewResponse;
import com.group8.appcarservice.model.response.CarDetailResponse;
import com.group8.appcarservice.model.response.CarListResponse;
import com.group8.appcarservice.model.response.CarResponse;
import com.group8.appcarservice.model.response.ConversationResponse;
import com.group8.appcarservice.model.response.MessageResponse;
import com.group8.appcarservice.model.response.ReviewDTO;
import com.group8.appcarservice.model.response.UserProfileResponse;
import com.group8.appcarservice.model.response.UserSearchResponse;
import com.group8.appcarservice.utils.SharedPrefManager;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;

/**
 * Offline implementation of {@link ApiService} backed by Room + in-memory calculations.
 */
public class LocalApiService implements ApiService {

    private static final DateTimeFormatter ISO_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
    private static final DateTimeFormatter CHAT_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    private final Context context;
    private final AppDatabase database;
    private final UserDao userDao;
    private final CarDao carDao;
    private final BookingDao bookingDao;
    private final ReviewDao reviewDao;
    private final ConversationDao conversationDao;
    private final MessageDao messageDao;
    private final PostDao postDao;

    public LocalApiService(Context context) {
        this.context = context.getApplicationContext();
        this.database = AppDatabase.getInstance(this.context);
        this.userDao = database.userDao();
        this.carDao = database.carDao();
        this.bookingDao = database.bookingDao();
        this.reviewDao = database.reviewDao();
        this.conversationDao = database.conversationDao();
        this.messageDao = database.messageDao();
        this.postDao = database.postDao();
    }

    // region ApiService implementation

    @Override
    public Call<ApiResponse<UserProfileResponse>> getUserProfile(String token) {
        long userId = resolveUserId(token);
        if (userId <= 0) {
            return ImmediateCall.success(errorResponse("Không xác định được người dùng."));
        }
        UserEntity user = userDao.getById(userId);
        if (user == null) {
            return ImmediateCall.success(errorResponse("Người dùng không tồn tại."));
        }
        return ImmediateCall.success(successResponse(toUserProfile(user)));
    }

    @Override
    public Call<ApiResponse<UserProfileResponse>> getUserById(Long userId, String token) {
        if (userId == null) {
            return ImmediateCall.success(errorResponse("Thiếu mã người dùng."));
        }
        UserEntity user = userDao.getById(userId);
        if (user == null) {
            return ImmediateCall.success(errorResponse("Người dùng không tồn tại."));
        }
        return ImmediateCall.success(successResponse(toUserProfile(user)));
    }

    @Override
    public Call<ApiResponse<String>> register(RegisterRequest request) {
        if (request.getPassword() == null || !request.getPassword().equals(request.getConfirmPassword())) {
            return ImmediateCall.success(errorResponse("Mật khẩu xác nhận không trùng khớp."));
        }
        if (userDao.findByUsername(request.getUsername()) != null) {
            return ImmediateCall.success(errorResponse("Tên đăng nhập đã tồn tại."));
        }
        if (userDao.findByEmail(request.getEmail()) != null) {
            return ImmediateCall.success(errorResponse("Email đã được đăng ký."));
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setName(request.getUsername());
        user.setRole("RENTER");
        user.setCreatedAt(nowIso());
        userDao.insert(user);

        return ImmediateCall.success(successMessage("Đăng ký thành công. Vui lòng đăng nhập."));
    }

    @Override
    public Call<ApiResponse<String>> login(LoginRequest request) {
        UserEntity user = userDao.findByUsername(request.getUsername());
        android.util.Log.d("LoginDebug", "Fetched user: " + (user != null ? user.getUsername() : "null") + ", password: " + (user != null ? user.getPassword() : "null") + ", input password: " + request.getPassword());
        if (user == null || !TextUtils.equals(user.getPassword(), request.getPassword())) {
            return ImmediateCall.success(errorResponse("Sai tài khoản hoặc mật khẩu."));
        }
        String token = String.valueOf(user.getId());
        SharedPrefManager.getInstance(context).saveToken(token);
        SharedPrefManager.getInstance(context).saveUserId(user.getId());
        return ImmediateCall.success(successResponseWithMessage(token, "Đăng nhập thành công."));
    }

    @Override
    public Call<ApiResponse<String>> forgotPassword(ForgotPasswordRequest request) {
        UserEntity user = userDao.findByEmail(request.getEmail());
        if (user == null) {
            return ImmediateCall.success(errorResponse("Email chưa được đăng ký."));
        }
        return ImmediateCall.success(successMessage("Mã OTP (123456) đã được gửi tới email của bạn."));
    }

    @Override
    public Call<ApiResponse<String>> verifyOtp(VerifyOtpRequest request) {
        if ("123456".equals(request.getOtpCode())) {
            return ImmediateCall.success(successMessage("Xác minh OTP thành công."));
        }
        return ImmediateCall.success(errorResponse("Mã OTP không hợp lệ."));
    }

    @Override
    public Call<ApiResponse<String>> resetPassword(ResetPasswordRequest request) {
        UserEntity user = userDao.findByEmail(request.getEmail());
        if (user == null) {
            return ImmediateCall.success(errorResponse("Email chưa được đăng ký."));
        }
        user.setPassword(request.getNewPassword());
        userDao.update(user);
        return ImmediateCall.success(successMessage("Đổi mật khẩu thành công."));
    }

    @Override
    public Call<ApiResponse<List<ConversationResponse>>> getConversations(String token) {
        long currentUserId = resolveUserId(token);
        if (currentUserId <= 0) {
            return ImmediateCall.success(errorResponseList("Không xác định được người dùng."));
        }
        List<ConversationEntity> conversations = conversationDao.getForUser(currentUserId);
        List<ConversationResponse> responses = new ArrayList<>();
        for (ConversationEntity conversation : conversations) {
            responses.add(toConversation(conversation, currentUserId));
        }
        return ImmediateCall.success(successResponse(responses));
    }

    @Override
    public Call<ApiResponse<List<MessageResponse>>> getMessagesByConversation(Long conversationId, String token) {
        if (conversationId == null) {
            return ImmediateCall.success(errorResponseList("Thiếu mã hội thoại."));
        }
        List<MessageEntity> messages = messageDao.getByConversation(conversationId);
        List<MessageResponse> responses = new ArrayList<>();
        for (MessageEntity entity : messages) {
            responses.add(toMessage(entity));
        }
        return ImmediateCall.success(successResponse(responses));
    }

    @Override
    public Call<ApiResponse<MessageResponse>> sendMessage(MessageRequest messageRequest, String token) {
        long senderId = resolveUserId(token);
        if (senderId <= 0) {
            return ImmediateCall.success(errorResponse("Không xác định được người dùng gửi."));
        }
        long receiverId = messageRequest.getReceiverId();
        ConversationEntity conversation = findOrCreateConversation(senderId, receiverId);

        MessageEntity message = new MessageEntity();
        message.setConversationId(conversation.getId());
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(messageRequest.getContent());
        message.setSharedPostId(messageRequest.getSharedPostId());
        message.setMessageType(messageRequest.getMessageType() == null ? "TEXT" : messageRequest.getMessageType());
        message.setStatus("SENT");
        message.setTimestamp(nowChat());
        long messageId = messageDao.insert(message);
        message.setId(messageId);

        conversation.setLastMessageContent(message.getContent());
        conversation.setLastMessageTimestamp(message.getTimestamp());
        conversationDao.insert(conversation);

        return ImmediateCall.success(successResponse(toMessage(message)));
    }

    @Override
    public Call<ApiResponse<List<UserSearchResponse>>> searchUsers(String keyword, String token) {
        long currentUserId = resolveUserId(token);
        if (currentUserId <= 0) {
            return ImmediateCall.success(errorResponseList("Không xác định được người dùng."));
        }
        if (TextUtils.isEmpty(keyword)) {
            return ImmediateCall.success(successResponse(Collections.emptyList()));
        }
        List<UserEntity> users = userDao.searchUsers(keyword, currentUserId);
        List<UserSearchResponse> responses = new ArrayList<>();
        for (UserEntity user : users) {
            UserSearchResponse response = new UserSearchResponse();
            response.setUserId(user.getId());
            response.setName(user.getName());
            response.setEmail(user.getEmail());
            response.setImageUrl(nonNull(user.getImageUrl()));
            responses.add(response);
        }
        return ImmediateCall.success(successResponse(responses));
    }

    @Override
    public Call<ApiResponse<List<CarListResponse>>> searchCars(SearchCarRequest request) {
        List<CarEntity> cars = carDao.search(
                emptyToNull(request.getLocation()),
                emptyToNull(request.getBrand()),
                request.getSeats(),
                emptyToNull(request.getGearType()),
                emptyToNull(request.getFuelType()),
                request.getDriverRequired(),
                request.getPriceFrom(),
                request.getPriceTo()
        );
        List<CarListResponse> responses = new ArrayList<>();
        for (CarEntity car : cars) {
            responses.add(toCarList(car));
        }
        return ImmediateCall.success(successResponse(responses));
    }

    @Override
    public Call<ApiResponse<CarDetailResponse>> getCarDetail(Long carId) {
        if (carId == null) {
            return ImmediateCall.success(errorResponse("Thiếu mã xe."));
        }
        CarWithOwner carWithOwner = carDao.getCarWithOwner(carId);
        if (carWithOwner == null || carWithOwner.getCar() == null) {
            return ImmediateCall.success(errorResponse("Không tìm thấy thông tin xe."));
        }
        List<ReviewEntity> reviews = reviewDao.getReviewsForCar(carId);
        return ImmediateCall.success(successResponse(toCarDetail(carWithOwner, reviews)));
    }

    @Override
    public Call<ApiResponse<BookingPreviewResponse>> bookingPreview(BookingPreviewRequest request) {
        CarEntity car = request.getCarId() == null ? null : carDao.getById(request.getCarId());
        if (car == null) {
            return ImmediateCall.success(errorResponse("Không tìm thấy xe để đặt."));
        }
        BookingPreviewResponse response = buildPreview(car, request);
        return ImmediateCall.success(successResponse(response));
    }

    @Override
    public Call<ApiResponse<String>> confirmBooking(BookingPreviewRequest request) {
        long renterId = getCurrentUserId();
        if (renterId <= 0) {
            return ImmediateCall.success(errorResponse("Bạn cần đăng nhập để đặt xe."));
        }
        CarEntity car = request.getCarId() == null ? null : carDao.getById(request.getCarId());
        if (car == null) {
            return ImmediateCall.success(errorResponse("Không tìm thấy xe."));
        }
        BookingPreviewResponse preview = buildPreview(car, request);

        BookingEntity booking = new BookingEntity();
        booking.setCarId(car.getId());
        booking.setRenterId(renterId);
        booking.setOwnerId(car.getOwnerId());
        booking.setStartDate(request.getStartDate());
        booking.setEndDate(request.getEndDate());
        booking.setPickupLocation(request.getPickupLocation());
        booking.setDropoffLocation(request.getDropoffLocation());
        booking.setInsuranceSelected(request.isInsuranceSelected());
        booking.setDeliverySelected(request.isDeliverySelected());
        booking.setDriverRequired(request.isDriverRequired());
        booking.setStatus("Pending");
        booking.setTotalPrice(preview.getTotalPrice());
        booking.setCreatedAt(request.getStartDate());
        booking.setUpdatedAt(request.getStartDate());
        bookingDao.insert(booking);

        refreshCarStats(car.getId());
        return ImmediateCall.success(successMessage("Đặt xe thành công."));
    }

    @Override
    public Call<ApiResponse<String>> editProfile(EditProfileRequest request, String token) {
        long userId = resolveUserId(token);
        if (userId <= 0) {
            return ImmediateCall.success(errorResponse("Không xác định được người dùng."));
        }
        UserEntity user = userDao.getById(userId);
        if (user == null) {
            return ImmediateCall.success(errorResponse("Không tìm thấy thông tin người dùng."));
        }
        user.setName(request.getName());
        user.setPhone(request.getPhone());
        user.setBirthdate(request.getBirthdate());
        user.setGender(request.getGender());
        user.setAddress(request.getAddress());
        userDao.update(user);
        return ImmediateCall.success(successMessage("Cập nhật hồ sơ thành công."));
    }

    @Override
    public Call<ApiResponse<String>> addCar(AddCarRequest request, String token) {
        long ownerId = resolveUserId(token);
        if (ownerId <= 0) {
            return ImmediateCall.success(errorResponse("Bạn cần đăng nhập để thêm xe."));
        }
        CarEntity car = new CarEntity();
        car.setOwnerId(ownerId);
        car.setName(request.getName());
        car.setBrand(request.getBrand());
        car.setDescription(request.getDescription());
        car.setGearType(request.getGearType());
        car.setSeats(request.getSeats());
        car.setFuelType(request.getFuelType());
        car.setEnergyConsumption(request.getEnergyConsumption());
        car.setImageUrl(request.getImageUrl());
        car.setDriverRequired(request.isDriverRequired());
        car.setLocation(request.getLocation());
        car.setPrice(request.getPrice());
        car.setFeatures(request.getFeatures());
        car.setStatus("AVAILABLE");
        car.setAvgRating(5.0);
        car.setTripCount(0);
        car.setCreatedAt(nowIso());
        carDao.insert(car);
        return ImmediateCall.success(successMessage("Đăng ký xe thành công."));
    }

    @Override
    public Call<ApiResponse<List<CarResponse>>> getMyCars(String token) {
        long ownerId = resolveUserId(token);
        if (ownerId <= 0) {
            return ImmediateCall.success(errorResponseList("Bạn cần đăng nhập."));
        }
        List<CarEntity> cars = carDao.getByOwner(ownerId);
        List<CarResponse> responses = new ArrayList<>();
        for (CarEntity car : cars) {
            responses.add(toCarResponse(car));
        }
        return ImmediateCall.success(successResponse(responses));
    }

    @Override
    public Call<ApiResponse<String>> createPost(PostRequest request, String token) {
        long ownerId = resolveUserId(token);
        if (ownerId <= 0) {
            return ImmediateCall.success(errorResponse("Bạn cần đăng nhập để đăng bài."));
        }
        CarEntity car = carDao.getById(request.getCarId());
        if (car == null || car.getOwnerId() != ownerId) {
            return ImmediateCall.success(errorResponse("Bạn không sở hữu chiếc xe này."));
        }
        PostEntity post = new PostEntity();
        post.setCarId(car.getId());
        post.setOwnerId(ownerId);
        post.setPricePerDay(request.getPricePerDay());
        post.setPickupTime(request.getPickupTime());
        post.setDropoffTime(request.getDropoffTime());
        post.setDescription(request.getDescription());
        post.setCreatedAt(nowIso());
        postDao.insert(post);
        return ImmediateCall.success(successMessage("Đăng bài thành công."));
    }

    @Override
    public Call<ApiResponse<List<BookingHistoryResponse>>> getBookingHistory() {
        long userId = getCurrentUserId();
        if (userId <= 0) {
            return ImmediateCall.success(errorResponseList("Bạn cần đăng nhập."));
        }
        List<BookingDetail> bookings = bookingDao.getBookingsForRenter(userId);
        List<BookingHistoryResponse> responses = toBookingHistoryList(bookings);
        return ImmediateCall.success(successResponse(responses));
    }

    @Override
    public Call<ApiResponse<List<BookingHistoryResponse>>> getMyBookings() {
        long userId = getCurrentUserId();
        if (userId <= 0) {
            return ImmediateCall.success(errorResponseList("Bạn cần đăng nhập."));
        }
        List<BookingDetail> bookings = bookingDao.getBookingsForOwner(userId);
        List<BookingHistoryResponse> responses = toBookingHistoryList(bookings);
        return ImmediateCall.success(successResponse(responses));
    }

    @Override
    public Call<ApiResponse<BookingDetailResponse>> getBookingDetail(Long bookingId) {
        if (bookingId == null) {
            return ImmediateCall.success(errorResponse("Thiếu mã đơn đặt."));
        }
        BookingDetail detail = bookingDao.getBookingDetail(bookingId);
        if (detail == null) {
            return ImmediateCall.success(errorResponse("Không tìm thấy đơn đặt xe."));
        }
        return ImmediateCall.success(successResponse(toBookingDetail(detail)));
    }

    @Override
    public Call<ApiResponse<String>> updateBookingStatus(UpdateStatusRequest request) {
        if (request.getBookingId() == null) {
            return ImmediateCall.success(errorResponse("Thiếu mã đơn đặt."));
        }
        bookingDao.updateStatus(request.getBookingId(), request.getStatus(), request.getReason(), nowIso());
        return ImmediateCall.success(successMessage("Cập nhật trạng thái thành công."));
    }

    @Override
    public Call<ApiResponse<String>> submitReview(ReviewRequest request) {
        BookingEntity booking = bookingDao.getById(request.getBookingId());
        if (booking == null) {
            return ImmediateCall.success(errorResponse("Không tìm thấy đơn đặt để đánh giá."));
        }
        if (reviewDao.getByBooking(request.getBookingId()) != null) {
            return ImmediateCall.success(errorResponse("Đơn đặt xe này đã được đánh giá."));
        }
        long reviewerId = booking.getRenterId();
        UserEntity user = userDao.getById(reviewerId);
        ReviewEntity review = new ReviewEntity();
        review.setBookingId(request.getBookingId());
        review.setCarId(booking.getCarId());
        review.setReviewerId(reviewerId);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setName(user != null ? user.getName() : "Khách hàng");
        review.setImageUrl(user != null ? nonNull(user.getImageUrl()) : "");
        review.setCreatedAt(nowIso());
        reviewDao.insert(review);
        refreshCarStats(booking.getCarId());
        return ImmediateCall.success(successMessage("Đã gửi đánh giá."));
    }

    @Override
    public Call<ApiResponse<String>> updateCar(Long carId, EditCarRequest request) {
        if (carId == null) {
            return ImmediateCall.success(errorResponse("Thiếu mã xe."));
        }
        CarEntity car = carDao.getById(carId);
        if (car == null) {
            return ImmediateCall.success(errorResponse("Không tìm thấy xe."));
        }
        car.setName(request.getName());
        car.setBrand(request.getBrand());
        car.setDescription(request.getDescription());
        car.setGearType(request.getGearType());
        car.setSeats(request.getSeats());
        car.setFuelType(request.getFuelType());
        car.setEnergyConsumption(request.getEnergyConsumption());
        car.setImageUrl(request.getImageUrl());
        car.setDriverRequired(request.isDriverRequired());
        car.setLocation(request.getLocation());
        car.setPrice(request.getPrice());
        car.setFeatures(request.getFeatures());
        carDao.update(car);
        return ImmediateCall.success(successMessage("Cập nhật xe thành công."));
    }

    @Override
    public Call<ApiResponse<String>> updateReview(long reviewId, ReviewRequest request) {
        ReviewEntity review = reviewDao.getById(reviewId);
        if (review == null) {
            return ImmediateCall.success(errorResponse("Không tìm thấy đánh giá."));
        }
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        reviewDao.update(review);
        refreshCarStats(review.getCarId());
        return ImmediateCall.success(successMessage("Cập nhật đánh giá thành công."));
    }

    @Override
    public Call<ApiResponse<String>> deleteReview(long reviewId) {
        ReviewEntity review = reviewDao.getById(reviewId);
        if (review == null) {
            return ImmediateCall.success(errorResponse("Không tìm thấy đánh giá."));
        }
        long carId = review.getCarId();
        reviewDao.delete(review);
        refreshCarStats(carId);
        return ImmediateCall.success(successMessage("Đã xóa đánh giá."));
    }

    // endregion

    // region Mapping helpers

    private UserProfileResponse toUserProfile(UserEntity user) {
        UserProfileResponse response = new UserProfileResponse();
        response.setUserId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setGender(user.getGender());
        response.setBirthdate(user.getBirthdate());
        response.setAddress(user.getAddress());
        response.setImageUrl(nonNull(user.getImageUrl()));
        response.setRole(user.getRole());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }

    private CarListResponse toCarList(CarEntity car) {
        CarListResponse response = new CarListResponse();
        response.setCarId(car.getId());
        response.setName(car.getName());
        response.setBrand(car.getBrand());
        response.setGearType(car.getGearType());
        response.setSeats(car.getSeats());
        response.setFuelType(car.getFuelType());
        response.setLocation(car.getLocation());
        response.setImageUrl(nonNull(car.getImageUrl()));
        response.setPrice(car.getPrice());
        response.setOwnerId(car.getOwnerId());
        response.setAvgRating(car.getAvgRating());
        response.setTripCount(car.getTripCount());
        return response;
    }

    private CarDetailResponse toCarDetail(CarWithOwner carWithOwner, List<ReviewEntity> reviewEntities) {
        CarEntity car = carWithOwner.getCar();
        CarDetailResponse response = new CarDetailResponse();
        response.setId(car.getId());
        response.setName(car.getName());
        response.setBrand(car.getBrand());
        response.setDescription(car.getDescription());
        response.setGearType(car.getGearType());
        response.setSeats(car.getSeats());
        response.setFuelType(car.getFuelType());
        response.setEnergyConsumption(car.getEnergyConsumption());
        response.setHasEtc(car.getFeatures());
        response.setLocation(car.getLocation());
        response.setPrice(car.getPrice());
        response.setImageUrl(nonNull(car.getImageUrl()));
        response.setStatus(car.getStatus());
        response.setDriverRequired(car.isDriverRequired());
        response.setCreatedAt(car.getCreatedAt());
        response.setAvgRating(car.getAvgRating());
        response.setTripCount(car.getTripCount());
        response.setOwnerName(carWithOwner.getOwnerName());
        response.setOwnerImage(carWithOwner.getOwnerImageUrl());
        response.setOwnerAvgRating(4.7);
        response.setOwnerTripCount(Math.max(car.getTripCount(), 10));

        List<ReviewDTO> reviewDTOs = new ArrayList<>();
        for (ReviewEntity review : reviewEntities) {
            reviewDTOs.add(toReview(review));
        }
        response.setReviews(reviewDTOs);
        return response;
    }

    private ReviewDTO toReview(ReviewEntity review) {
        ReviewDTO dto = new ReviewDTO();
        dto.setReviewId(review.getId());
        dto.setCarId(review.getCarId());
        dto.setComment(review.getComment());
        dto.setRating(review.getRating());
        dto.setCreatedAt(review.getCreatedAt());
        dto.setName(review.getName());
        dto.setImageUrl(nonNull(review.getImageUrl()));
        return dto;
    }

    private List<BookingHistoryResponse> toBookingHistoryList(List<BookingDetail> details) {
        List<BookingHistoryResponse> responses = new ArrayList<>();
        for (BookingDetail detail : details) {
            BookingHistoryResponse response = new BookingHistoryResponse();
            BookingEntity booking = detail.getBooking();
            CarEntity car = detail.getCar();
            response.setBookingId(booking.getId());
            response.setCarName(car != null ? car.getName() : "");
            response.setCarImageUrl(car != null ? nonNull(car.getImageUrl()) : "");
            response.setStartDate(booking.getStartDate());
            response.setEndDate(booking.getEndDate());
            response.setTotalPrice(booking.getTotalPrice());
            response.setPickupLocation(booking.getPickupLocation());
            response.setDropoffLocation(booking.getDropoffLocation());
            response.setStatus(booking.getStatus());
            response.setInsuranceSelected(booking.isInsuranceSelected());
            response.setDeliverySelected(booking.isDeliverySelected());
            response.setDriverRequired(booking.isDriverRequired());
            response.setCancelReason(booking.getCancelReason());
            responses.add(response);
        }
        return responses;
    }

    private BookingDetailResponse toBookingDetail(BookingDetail detail) {
        BookingEntity booking = detail.getBooking();
        CarEntity car = detail.getCar();
        UserEntity renter = detail.getRenter();
        UserEntity owner = detail.getOwner();

        BookingDetailResponse response = new BookingDetailResponse();
        response.setBookingId(booking.getId());
        response.setStartDate(booking.getStartDate());
        response.setEndDate(booking.getEndDate());
        response.setTotalPrice(booking.getTotalPrice());
        response.setPickupLocation(booking.getPickupLocation());
        response.setDropoffLocation(booking.getDropoffLocation());
        response.setStatus(booking.getStatus());
        response.setCreatedAt(booking.getCreatedAt());
        response.setUpdatedAt(booking.getUpdatedAt());
        response.setCancelReason(booking.getCancelReason());
        response.setInsuranceSelected(booking.isInsuranceSelected());
        response.setDeliverySelected(booking.isDeliverySelected());
        response.setDriverRequired(booking.isDriverRequired());

        if (car != null) {
            response.setCarId((int) car.getId());
            response.setCarName(car.getName());
            response.setCarImageUrl(nonNull(car.getImageUrl()));
            response.setCarPrice(car.getPrice());
        }
        if (renter != null) {
            response.setRenterId(renter.getId());
            response.setRenterName(renter.getName());
            response.setRenterPhone(renter.getPhone());
            response.setRenterImageUrl(nonNull(renter.getImageUrl()));
        }
        if (owner != null) {
            response.setOwnerId(owner.getId());
            response.setOwnerName(owner.getName());
            response.setOwnerPhone(owner.getPhone());
            response.setOwnerImageUrl(nonNull(owner.getImageUrl()));
        }
        ReviewEntity review = detail.getReview();
        if (review != null) {
            response.setReview(toReview(review));
        }
        return response;
    }

    private MessageResponse toMessage(MessageEntity entity) {
        return new MessageResponse(
                entity.getId(),
                entity.getConversationId(),
                entity.getSenderId(),
                entity.getReceiverId(),
                entity.getContent(),
                entity.getSharedPostId(),
                entity.getMessageType(),
                entity.getStatus(),
                entity.getTimestamp()
        );
    }

    private ConversationResponse toConversation(ConversationEntity conversation, long currentUserId) {
        long receiverId = conversation.getUserOneId() == currentUserId
                ? conversation.getUserTwoId()
                : conversation.getUserOneId();
        UserEntity receiver = userDao.getById(receiverId);
        return new ConversationResponse(
                conversation.getId(),
                receiverId,
                receiver != null ? receiver.getName() : "Người dùng",
                receiver != null ? nonNull(receiver.getImageUrl()) : "",
                nonNull(conversation.getLastMessageContent()),
                nonNull(conversation.getLastMessageTimestamp())
        );
    }

    private CarResponse toCarResponse(CarEntity car) {
        return new CarResponse(
                car.getId(),
                car.getName(),
                car.getBrand(),
                car.getDescription(),
                car.getGearType(),
                car.getSeats(),
                car.getFuelType(),
                car.getEnergyConsumption(),
                car.getImageUrl(),
                car.isDriverRequired(),
                bookingDao.countBookingsForCar(car.getId()),
                car.getFeatures()
        );
    }

    // endregion

    // region Private helpers

    private BookingPreviewResponse buildPreview(CarEntity car, BookingPreviewRequest request) {
        double days = strictlyPositiveDays(request.getStartDate(), request.getEndDate());
        double rentalPerDay = car.getPrice();
        double insurancePerDay = request.isInsuranceSelected() ? rentalPerDay * 0.1 : 0;
        double driverFeePerDay = request.isDriverRequired() ? rentalPerDay * 0.2 : 0;
        double deliveryFee = request.isDeliverySelected() ? 120_000 : 0;

        double totalBeforeDiscount = (rentalPerDay + insurancePerDay + driverFeePerDay) * days + deliveryFee;
        double discount = days >= 5 ? totalBeforeDiscount * 0.1 : 0;
        double totalPrice = totalBeforeDiscount - discount;
        double deposit = totalPrice * 0.3;
        double payLater = totalPrice - deposit;

        BookingPreviewResponse response = new BookingPreviewResponse();
        response.setRentalPricePerDay(rentalPerDay);
        response.setInsuranceFeePerDay(insurancePerDay);
        response.setDeliveryFee(deliveryFee);
        response.setTotalDays(days);
        response.setTotalBeforeDiscount(totalBeforeDiscount);
        response.setDiscountAmount(discount);
        response.setTotalPrice(totalPrice);
        response.setDepositAmount(deposit);
        response.setPayLaterAmount(payLater);
        response.setDriverRequired(driverFeePerDay);
        response.setPolicyNote("Áp dụng giảm 10% cho hợp đồng từ 5 ngày.");
        return response;
    }

    private double strictlyPositiveDays(String start, String end) {
        try {
            LocalDateTime startDate = LocalDateTime.parse(start, ISO_DATE_TIME);
            LocalDateTime endDate = LocalDateTime.parse(end, ISO_DATE_TIME);
            double days = Duration.between(startDate, endDate).toHours() / 24.0;
            return Math.max(days, 1.0);
        } catch (Exception e) {
            return 1.0;
        }
    }

    private ConversationEntity findOrCreateConversation(long userOne, long userTwo) {
        List<ConversationEntity> conversations = conversationDao.getForUser(userOne);
        for (ConversationEntity conversation : conversations) {
            if ((conversation.getUserOneId() == userOne && conversation.getUserTwoId() == userTwo) ||
                    (conversation.getUserOneId() == userTwo && conversation.getUserTwoId() == userOne)) {
                return conversation;
            }
        }
        ConversationEntity conversation = new ConversationEntity();
        conversation.setUserOneId(Math.min(userOne, userTwo));
        conversation.setUserTwoId(Math.max(userOne, userTwo));
        conversation.setLastMessageContent("");
        conversation.setLastMessageTimestamp(nowChat());
        long id = conversationDao.insert(conversation);
        conversation.setId(id);
        return conversation;
    }

    private void refreshCarStats(long carId) {
        CarEntity car = carDao.getById(carId);
        if (car == null) {
            return;
        }
        List<ReviewEntity> reviews = reviewDao.getReviewsForCar(carId);
        if (reviews.isEmpty()) {
            car.setAvgRating(5.0);
        } else {
            double total = 0;
            for (ReviewEntity review : reviews) {
                total += review.getRating();
            }
            car.setAvgRating(total / reviews.size());
        }
        car.setTripCount(bookingDao.countBookingsForCar(carId));
        carDao.update(car);
    }

    private long resolveUserId(String token) {
        if (TextUtils.isEmpty(token)) {
            return getCurrentUserId();
        }
        String normalized = token.replace("Bearer", "").trim();
        try {
            return Long.parseLong(normalized);
        } catch (NumberFormatException e) {
            return getCurrentUserId();
        }
    }

    private long getCurrentUserId() {
        long userId = SharedPrefManager.getInstance(context).getUserId();
        if (userId > 0) {
            return userId;
        }
        String token = SharedPrefManager.getInstance(context).getToken();
        if (!TextUtils.isEmpty(token)) {
            try {
                return Long.parseLong(token);
            } catch (NumberFormatException ignored) {
            }
        }
        return -1;
    }

    private String nowIso() {
        return LocalDateTime.now().format(ISO_DATE_TIME);
    }

    private String nowChat() {
        return LocalDateTime.now().format(CHAT_TIME);
    }

    private String nonNull(String value) {
        return value == null ? "" : value;
    }

    private String emptyToNull(String value) {
        return TextUtils.isEmpty(value) ? null : value;
    }

    private <T> ApiResponse<T> successResponse(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setData(data);
        response.setMessage(null);
        return response;
    }

    private ApiResponse<String> successMessage(String message) {
        ApiResponse<String> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setMessage(message);
        response.setData(null);
        return response;
    }

    private <T> ApiResponse<T> successResponseWithMessage(T data, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setMessage(message);
        response.setData(data);
        return response;
    }

    private <T> ApiResponse<T> errorResponse(String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage(message);
        response.setData(null);
        return response;
    }

    private <T> ApiResponse<List<T>> errorResponseList(String message) {
        ApiResponse<List<T>> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage(message);
        response.setData(Collections.emptyList());
        return response;
    }

    // endregion
}
