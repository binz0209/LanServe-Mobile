package com.example.lanserve.api;

import com.example.lanserve.models.AuthRequest;
import com.example.lanserve.models.AuthResponse;
import com.example.lanserve.models.Category;
import com.example.lanserve.models.Contract;
import com.example.lanserve.models.Message;
import com.example.lanserve.models.Notification;
import com.example.lanserve.models.Payment;
import com.example.lanserve.models.Project;
import com.example.lanserve.models.Proposal;
import com.example.lanserve.models.Review;
import com.example.lanserve.models.Skill;
import com.example.lanserve.models.User;
import com.example.lanserve.models.UserProfile;
import com.example.lanserve.models.Wallet;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    // ==================== AUTH ====================
    @POST("api/auth/login")
    Call<AuthResponse> login(@Body AuthRequest request);

    @POST("api/auth/register")
    Call<AuthResponse> register(@Body AuthRequest request);

    @POST("api/auth/google")
    Call<AuthResponse> googleLogin(@Body Map<String, String> request);

    @POST("api/auth/forgot-password")
    Call<Map<String, String>> forgotPassword(@Body Map<String, String> request);

    @POST("api/auth/reset-password")
    Call<Map<String, String>> resetPassword(@Body Map<String, String> request);

    // ==================== CATEGORIES ====================
    @GET("api/categories")
    Call<List<Category>> getCategories();

    // ==================== SKILLS ====================
    @GET("api/skills")
    Call<List<Skill>> getSkills();

    // ==================== PROJECTS ====================
    @GET("api/projects")
    Call<List<Project>> getProjects(@Header("Authorization") String token);

    @GET("api/projects/open")
    Call<List<Project>> getOpenProjects();

    @GET("api/projects/status/{status}")
    Call<List<Project>> getProjectsByStatus(@Path("status") String status);

    @GET("api/projects/by-owner/{ownerId}")
    Call<List<Project>> getProjectsByOwner(@Header("Authorization") String token, @Path("ownerId") String ownerId);

    @GET("api/projects/{id}")
    Call<Project> getProjectById(@Path("id") String id);

    @POST("api/projects")
    Call<Project> createProject(@Header("Authorization") String token, @Body Project project);

    @PUT("api/projects/{id}")
    Call<Project> updateProject(@Header("Authorization") String token, @Path("id") String id, @Body Project project);

    // ==================== USERS ====================
    @GET("api/users")
    Call<List<User>> getUsers(@Header("Authorization") String token);

    @GET("api/users/{id}")
    Call<User> getUserById(@Header("Authorization") String token, @Path("id") String id);

    // ==================== USER PROFILES ====================
    @GET("api/userprofiles/by-user/{userId}")
    Call<UserProfile> getUserProfile(@Header("Authorization") String token, @Path("userId") String userId);

    @GET("api/userprofiles/{id}")
    Call<UserProfile> getUserProfileById(@Header("Authorization") String token, @Path("id") String id);

    @GET("api/userprofiles/all")
    Call<List<UserProfile>> getAllUserProfiles(@Header("Authorization") String token);

    @POST("api/userprofiles")
    Call<UserProfile> createUserProfile(@Header("Authorization") String token, @Body UserProfile profile);

    @PUT("api/userprofiles/{id}")
    Call<UserProfile> updateUserProfile(@Header("Authorization") String token, @Path("id") String id, @Body UserProfile profile);

    // ==================== PROPOSALS ====================
    @GET("api/proposals/{id}")
    Call<Proposal> getProposalById(@Header("Authorization") String token, @Path("id") String id);

    @GET("api/proposals/by-project/{projectId}")
    Call<List<Proposal>> getProposalsByProject(@Header("Authorization") String token, @Path("projectId") String projectId);

    @GET("api/proposals/by-freelancer/{freelancerId}")
    Call<List<Proposal>> getProposalsByFreelancer(@Header("Authorization") String token, @Path("freelancerId") String freelancerId);

    @POST("api/proposals")
    Call<Proposal> createProposal(@Header("Authorization") String token, @Body Map<String, Object> proposal);

    @PUT("api/proposals/{id}/status/{status}")
    Call<Proposal> updateProposalStatus(@Header("Authorization") String token, @Path("id") String id, @Path("status") String status);

    @PUT("api/proposals/{id}/edit")
    Call<Map<String, Object>> editProposal(@Header("Authorization") String token, @Path("id") String id, @Body Map<String, Double> newBid);

    @POST("api/proposals/{id}/cancel")
    Call<Map<String, Object>> cancelProposal(@Header("Authorization") String token, @Path("id") String id);

    @POST("api/proposals/{id}/accept")
    Call<Map<String, Object>> acceptProposal(@Header("Authorization") String token, @Path("id") String id);

    // ==================== MESSAGES ====================
    @GET("api/messages/my")
    Call<List<Message>> getMyMessages(@Header("Authorization") String token);

    @GET("api/messages/my-conversations")
    Call<List<Map<String, Object>>> getMyConversations(@Header("Authorization") String token);

    @GET("api/messages/thread/{conversationKey}")
    Call<List<Message>> getThread(@Header("Authorization") String token, @Path("conversationKey") String conversationKey);

    @GET("api/messages/project/{projectId}")
    Call<List<Message>> getMessagesByProject(@Header("Authorization") String token, @Path("projectId") String projectId);

    @POST("api/messages")
    Call<Message> sendMessage(@Header("Authorization") String token, @Body Map<String, String> message);

    @POST("api/messages/{id}/read")
    Call<Message> markMessageAsRead(@Header("Authorization") String token, @Path("id") String id);

    @POST("api/messages/proposal")
    Call<Message> createProposalMessage(@Header("Authorization") String token, @Body Map<String, Object> dto);

    // ==================== CONTRACTS ====================
    @GET("api/contracts/{id}")
    Call<Contract> getContractById(@Header("Authorization") String token, @Path("id") String id);

    @GET("api/contracts/by-client/{clientId}")
    Call<List<Contract>> getContractsByClient(@Header("Authorization") String token, @Path("clientId") String clientId);

    @GET("api/contracts/by-freelancer/{freelancerId}")
    Call<List<Contract>> getContractsByFreelancer(@Header("Authorization") String token, @Path("freelancerId") String freelancerId);

    @POST("api/contracts")
    Call<Contract> createContract(@Header("Authorization") String token, @Body Contract contract);

    @PUT("api/contracts/{id}")
    Call<Contract> updateContract(@Header("Authorization") String token, @Path("id") String id, @Body Contract contract);

    // ==================== WALLETS ====================
    @GET("api/wallets/me")
    Call<Wallet> getMyWallet(@Header("Authorization") String token);

    @GET("api/wallets/{userId}")
    Call<Wallet> getWalletByUserId(@Header("Authorization") String token, @Path("userId") String userId);

    @GET("api/wallets")
    Call<List<Wallet>> getAllWallets(@Header("Authorization") String token);

    @POST("api/wallets/change-balance")
    Call<Map<String, Object>> changeBalance(@Header("Authorization") String token, @Body Map<String, Object> request);

    @GET("api/wallets/topups")
    Call<List<Map<String, Object>>> getTopupHistory(@Header("Authorization") String token, @Query("userId") String userId, @Query("take") Integer take, @Query("sort") String sort);

    @POST("api/wallets/payout")
    Call<Map<String, Object>> payout(@Header("Authorization") String token, @Body Map<String, Object> request);

    // ==================== PAYMENTS ====================
    @POST("api/payments/topup")
    Call<Map<String, String>> createTopup(@Body Map<String, Object> request);

    @GET("api/payments")
    Call<List<Payment>> getAllPayments(@Header("Authorization") String token);

    // ==================== REVIEWS ====================
    @GET("api/reviews/{id}")
    Call<Review> getReviewById(@Path("id") String id);

    @GET("api/reviews/by-project/{projectId}")
    Call<List<Review>> getReviewsByProject(@Path("projectId") String projectId);

    @GET("api/reviews/by-user/{userId}")
    Call<List<Review>> getReviewsByUser(@Path("userId") String userId);

    @POST("api/reviews")
    Call<Review> createReview(@Header("Authorization") String token, @Body Review review);

    // ==================== NOTIFICATIONS ====================
    @GET("api/notifications/mine")
    Call<List<Notification>> getMyNotifications(@Header("Authorization") String token);

    @GET("api/notifications/by-user/{userId}")
    Call<List<Notification>> getNotificationsByUser(@Header("Authorization") String token, @Path("userId") String userId);

    @POST("api/notifications")
    Call<Notification> createNotification(@Header("Authorization") String token, @Body Notification notification);

    @POST("api/notifications/{id}/read")
    Call<Notification> markNotificationAsRead(@Header("Authorization") String token, @Path("id") String id);
}
