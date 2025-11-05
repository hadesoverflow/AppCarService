package com.group8.appcarservice.data.remote;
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
import com.group8.appcarservice.model.request.UpdateStatusRequest;
import com.group8.appcarservice.model.request.VerifyOtpRequest;
import com.group8.appcarservice.model.response.BookingDetailResponse;
import com.group8.appcarservice.model.response.BookingHistoryResponse;
import com.group8.appcarservice.model.response.CarResponse;
import com.group8.appcarservice.model.response.ConversationResponse;
import com.group8.appcarservice.model.response.MessageResponse;
import com.group8.appcarservice.model.response.UserProfileResponse;
import com.group8.appcarservice.model.response.UserSearchResponse;
import com.group8.appcarservice.model.request.SearchCarRequest;
import com.group8.appcarservice.model.response.CarDetailResponse;
import com.group8.appcarservice.model.response.CarListResponse;
import com.group8.appcarservice.model.response.BookingPreviewResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @GET("/api/user/profile")

    Call<ApiResponse<UserProfileResponse>> getUserProfile(@Header("Authorization") String token);

    @GET("/api/user/{userId}")
    Call<ApiResponse<UserProfileResponse>> getUserById(
            @Path("userId") Long userId,
            @Header("Authorization") String token
    );

    @POST("/api/auth/register")
    Call<ApiResponse<String>> register(@Body RegisterRequest request);

    @POST("/api/auth/login")
    Call<ApiResponse<String>> login(@Body LoginRequest request);

    @POST("/api/auth/forgot-password")
    Call<ApiResponse<String>> forgotPassword(@Body ForgotPasswordRequest request);

    @POST("/api/auth/verify-otp")
    Call<ApiResponse<String>> verifyOtp(@Body VerifyOtpRequest request);

    @POST("/api/auth/reset-password")
    Call<ApiResponse<String>> resetPassword(@Body ResetPasswordRequest request);

    @GET("/api/user/conversations")
    Call<ApiResponse<List<ConversationResponse>>> getConversations(@Header("Authorization") String token);

    @GET("/api/user/messages/{conversationId}")

    Call<ApiResponse<List<MessageResponse>>> getMessagesByConversation(
            @Path("conversationId") Long conversationId,
            @Header("Authorization") String token
    );

    @POST("/api/user/message")

    Call<ApiResponse<MessageResponse>> sendMessage(
            @Body MessageRequest messageRequest,
            @Header("Authorization") String token
    );
    @GET("/api/user/search")
    Call<ApiResponse<List<UserSearchResponse>>> searchUsers(
            @Query("keyword") String keyword,
            @Header("Authorization") String token
    );

    @POST("/api/user/cars/list")
    Call<ApiResponse<List<CarListResponse>>> searchCars(@Body SearchCarRequest request);

    @GET("/api/user/car/{id}")
    Call<ApiResponse<CarDetailResponse>> getCarDetail(@Path("id") Long carId);

    @POST("/api/user/booking/preview")
    Call<ApiResponse<BookingPreviewResponse>> bookingPreview(@Body BookingPreviewRequest request);

    @POST("/api/user/booking/confirm")
    Call<ApiResponse<String>> confirmBooking(@Body BookingPreviewRequest request);

    @POST("/api/user/edit-profile")
    Call<ApiResponse<String>> editProfile(@Body EditProfileRequest request, @Header("Authorization") String token);

    @POST("/api/user/add-car")
    Call<ApiResponse<String>> addCar(@Body AddCarRequest request, @Header("Authorization") String token);

    @GET("/api/user/my-cars")
    Call<ApiResponse<List<CarResponse>>> getMyCars(@Header("Authorization") String token);

    @POST("/api/user/create-post")
    Call<ApiResponse<String>> createPost(@Body PostRequest request, @Header("Authorization") String token);

    @GET("/api/user/booking-history")
    Call<ApiResponse<List<BookingHistoryResponse>>> getBookingHistory();

    @GET("/api/user/my-bookings")
    Call<ApiResponse<List<BookingHistoryResponse>>> getMyBookings();
    @GET("/api/user/booking/{bookingId}")
    Call<ApiResponse<BookingDetailResponse>> getBookingDetail(@Path("bookingId") Long bookingId);
    @PATCH("/api/user/booking/update-status")
    Call<ApiResponse<String>> updateBookingStatus(@Body UpdateStatusRequest request);
    @POST("/api/user/review/add")
    Call<ApiResponse<String>> submitReview(@Body ReviewRequest request);

    @PUT("/api/user/edit-car/{carId}")
    Call<ApiResponse<String>> updateCar(@Path("carId") Long carId, @Body EditCarRequest request);

    @PUT("/api/user/review/update/{reviewId}")
    Call<ApiResponse<String>> updateReview(@Path("reviewId") long reviewId, @Body ReviewRequest request);

    @DELETE("/api/user/review/delete/{reviewId}")
    Call<ApiResponse<String>> deleteReview(@Path("reviewId") long reviewId);

}
