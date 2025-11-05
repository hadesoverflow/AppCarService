package com.group8.appcarservice.data.local.db;

import com.group8.appcarservice.data.local.BookingDao;
import com.group8.appcarservice.data.local.CarDao;
import com.group8.appcarservice.data.local.ConversationDao;
import com.group8.appcarservice.data.local.MessageDao;
import com.group8.appcarservice.data.local.PostDao;
import com.group8.appcarservice.data.local.ReviewDao;
import com.group8.appcarservice.data.local.UserDao;
import com.group8.appcarservice.data.local.db.entity.BookingEntity;
import com.group8.appcarservice.data.local.db.entity.CarEntity;
import com.group8.appcarservice.data.local.db.entity.ConversationEntity;
import com.group8.appcarservice.data.local.db.entity.MessageEntity;
import com.group8.appcarservice.data.local.db.entity.PostEntity;
import com.group8.appcarservice.data.local.db.entity.ReviewEntity;
import com.group8.appcarservice.data.local.db.entity.UserEntity;
import okio.Timeout;


import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Seed database with static demo data so the application works offline.
 */
final class DatabaseSeeder {

    private DatabaseSeeder() {
    }

    static void seed(AppDatabase database) {
        UserDao userDao = database.userDao();
        if (userDao.countUsers() > 0) {
            return;
        }

        long ownerId = userDao.insert(buildUser(
                "chuongnguyen22",
                "Chuongnn12.work@gmail.com",
                "123456",
                "Chương Nguyễn",
                "0987654321",
                "Quận 1, TP.HCM",
                "Nam",
                "2001-22-12",
                "https://images.pexels.com/photos/220453/pexels-photo-220453.jpeg",
                "OWNER"
        ));

        long renterId = userDao.insert(buildUser(
                "thu.renter",
                "renter@example.com",
                "123456",
                "Trần Thu",
                "0912345678",
                "Quận 3, TP.HCM",
                "Nữ",
                "1995-08-30",
                "https://images.pexels.com/photos/415829/pexels-photo-415829.jpeg",
                "RENTER"
        ));

        long supportId = userDao.insert(buildUser(
                "support.agent",
                "support@example.com",
                "123456",
                "CSKH AppCarService",
                "0909009009",
                "Quận 5, TP.HCM",
                null,
                null,
                "",
                "SUPPORT"
        ));

        CarDao carDao = database.carDao();
        CarEntity car1 = buildCar(
                ownerId,
                "VinFast VF8",
                "VinFast",
                "SUV thuần điện, tầm hoạt động 420km.",
                "Automatic",
                5,
                "Electric",
                18.5,
                "123 Nguyễn Huệ, Quận 1",
                1500_000,
                "https://images.pexels.com/photos/112460/pexels-photo-112460.jpeg",
                true,
                Arrays.asList("Bluetooth", "Camera lùi", "Túi khí an toàn", "Cửa sổ trời"),
                4.8,
                42,
                "AVAILABLE"
        );

        CarEntity car2 = buildCar(
                ownerId,
                "Toyota Vios G",
                "Toyota",
                "Sedan bền bỉ, tiết kiệm nhiên liệu.",
                "Automatic",
                5,
                "Gasoline",
                6.8,
                "45 Lê Lợi, Quận 1",
                900_000,
                "https://images.pexels.com/photos/358070/pexels-photo-358070.jpeg",
                false,
                Arrays.asList("Camera lùi", "Bluetooth", "Khe cắm USB"),
                4.5,
                58,
                "AVAILABLE"
        );

        CarEntity car3 = buildCar(
                ownerId,
                "Ford Ranger Wildtrak",
                "Ford",
                "Bán tải mạnh mẽ, phù hợp phượt và công tác.",
                "Automatic",
                5,
                "Diesel",
                8.5,
                "22 Trần Não, TP.Thủ Đức",
                1_200_000,
                "https://images.pexels.com/photos/120049/pexels-photo-120049.jpeg",
                true,
                Arrays.asList("Camera hành trình", "ETC", "Ghế trẻ em"),
                4.6,
                33,
                "AVAILABLE"
        );

        car1.setId(carDao.insert(car1));
        car2.setId(carDao.insert(car2));
        car3.setId(carDao.insert(car3));

        BookingDao bookingDao = database.bookingDao();
        BookingEntity booking1 = buildBooking(
                car1.getId(),
                renterId,
                ownerId,
                "2024-11-10T08:00:00",
                "2024-11-12T18:00:00",
                3_000_000,
                "12 Hai Bà Trưng, Quận 1",
                "22 Nguyễn Du, Quận 1",
                "Completed",
                true,
                true,
                true
        );
        long booking1Id = bookingDao.insert(booking1);

        BookingEntity booking2 = buildBooking(
                car2.getId(),
                renterId,
                ownerId,
                "2024-11-20T09:00:00",
                "2024-11-25T09:00:00",
                4_500_000,
                "45 Lê Lợi, Quận 1",
                "45 Lê Lợi, Quận 1",
                "Pending",
                false,
                false,
                false
        );
        bookingDao.insert(booking2);

        ReviewDao reviewDao = database.reviewDao();
        ReviewEntity review = new ReviewEntity();
        review.setCarId(car1.getId());
        review.setBookingId(booking1Id);
        review.setReviewerId(renterId);
        review.setName("Trần Thu");
        review.setImageUrl("https://images.pexels.com/photos/415829/pexels-photo-415829.jpeg");
        review.setRating(4.5);
        review.setComment("Xe mới, sạch sẽ, chủ xe hỗ trợ tận tình.");
        review.setCreatedAt("2024-11-13T10:30:00");
        reviewDao.insert(review);

        PostDao postDao = database.postDao();
        PostEntity post = new PostEntity();
        post.setCarId(car3.getId());
        post.setOwnerId(ownerId);
        post.setPricePerDay(1_400_000);
        post.setPickupTime("08:00:00");
        post.setDropoffTime("20:00:00");
        post.setDescription("Cho thuê dài ngày, giảm 10% cho hợp đồng trên 1 tuần.");
        post.setCreatedAt("2024-11-05T09:00:00");
        postDao.insert(post);

        ConversationDao conversationDao = database.conversationDao();
        MessageDao messageDao = database.messageDao();

        ConversationEntity conversation = new ConversationEntity();
        conversation.setUserOneId(renterId);
        conversation.setUserTwoId(ownerId);
        conversation.setLastMessageContent("Hẹn gặp anh 8h sáng mai nhé!");
        conversation.setLastMessageTimestamp("2024-11-09 21:30:00");
        long conversationId = conversationDao.insert(conversation);

        List<MessageEntity> seedMessages = Arrays.asList(
                buildMessage(conversationId, renterId, ownerId, "Chào anh Nam, xe còn sẵn không ạ?", "2024-11-09 20:05:00"),
                buildMessage(conversationId, ownerId, renterId, "Chào Thu, xe vẫn đang trống em nhé.", "2024-11-09 20:10:00"),
                buildMessage(conversationId, renterId, ownerId, "Vậy mai em qua nhận xe ạ.", "2024-11-09 21:28:00"),
                buildMessage(conversationId, ownerId, renterId, "Ok em, hẹn gặp 8h sáng mai nhé!", "2024-11-09 21:30:00")
        );
        for (MessageEntity seedMessage : seedMessages) {
            conversation.setLastMessageContent(seedMessage.getContent());
            conversation.setLastMessageTimestamp(seedMessage.getTimestamp());
            messageDao.insert(seedMessage);
        }
        conversationDao.insert(conversation);
    }

    private static UserEntity buildUser(String username,
                                        String email,
                                        String password,
                                        String name,
                                        String phone,
                                        String address,
                                        String gender,
                                        String birthdate,
                                        String imageUrl,
                                        String role) {
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);
        user.setName(name);
        user.setPhone(phone);
        user.setAddress(address);
        user.setGender(gender);
        user.setBirthdate(birthdate);
        user.setImageUrl(imageUrl);
        user.setRole(role);
        user.setCreatedAt("2024-01-01T00:00:00");
        return user;
    }

    private static CarEntity buildCar(long ownerId,
                                      String name,
                                      String brand,
                                      String description,
                                      String gearType,
                                      int seats,
                                      String fuelType,
                                      double energyConsumption,
                                      String location,
                                      double price,
                                      String imageUrl,
                                      boolean driverRequired,
                                      List<String> features,
                                      double avgRating,
                                      long tripCount,
                                      String status) {
        CarEntity car = new CarEntity();
        car.setOwnerId(ownerId);
        car.setName(name);
        car.setBrand(brand);
        car.setDescription(description);
        car.setGearType(gearType);
        car.setSeats(seats);
        car.setFuelType(fuelType);
        car.setEnergyConsumption(energyConsumption);
        car.setLocation(location);
        car.setPrice(price);
        car.setImageUrl(imageUrl);
        car.setDriverRequired(driverRequired);
        car.setFeatures(features);
        car.setAvgRating(avgRating);
        car.setTripCount(tripCount);
        car.setStatus(status);
        car.setCreatedAt("2024-10-01T10:00:00");
        return car;
    }

    private static BookingEntity buildBooking(long carId,
                                              long renterId,
                                              long ownerId,
                                              String startDate,
                                              String endDate,
                                              double totalPrice,
                                              String pickupLocation,
                                              String dropoffLocation,
                                              String status,
                                              boolean insurance,
                                              boolean delivery,
                                              boolean driverRequired) {
        BookingEntity booking = new BookingEntity();
        booking.setCarId(carId);
        booking.setRenterId(renterId);
        booking.setOwnerId(ownerId);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setTotalPrice(totalPrice);
        booking.setPickupLocation(pickupLocation);
        booking.setDropoffLocation(dropoffLocation);
        booking.setStatus(status);
        booking.setCancelReason(null);
        booking.setInsuranceSelected(insurance);
        booking.setDeliverySelected(delivery);
        booking.setDriverRequired(driverRequired);
        booking.setCreatedAt(startDate);
        booking.setUpdatedAt(endDate);
        return booking;
    }

    private static MessageEntity buildMessage(long conversationId,
                                              long senderId,
                                              long receiverId,
                                              String content,
                                              String timestamp) {
        MessageEntity message = new MessageEntity();
        message.setConversationId(conversationId);
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setSharedPostId(null);
        message.setMessageType("TEXT");
        message.setStatus("SENT");
        message.setTimestamp(timestamp);
        return message;
    }
}
