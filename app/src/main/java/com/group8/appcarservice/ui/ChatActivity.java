package com.group8.appcarservice.ui;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.group8.appcarservice.R;
import com.group8.appcarservice.adapter.MessageAdapter;
import com.group8.appcarservice.data.remote.ApiService;
import com.group8.appcarservice.data.remote.RetrofitClient;
import com.group8.appcarservice.model.ApiResponse;
import com.group8.appcarservice.model.response.MessageResponse;
import com.group8.appcarservice.model.request.MessageRequest;
import com.group8.appcarservice.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatActivity extends AppCompatActivity {

    private TextView txtReceiverName;
    private RecyclerView recyclerMessages;
    private EditText edtMessage;
    private ImageView btnSend;

    private MessageAdapter adapter;
    private List<MessageResponse> messageList;

    private long conversationId;
    private long currentUserId;
    private long receiverId;
    private String receiverName;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        txtReceiverName = findViewById(R.id.txtReceiverName);
        recyclerMessages = findViewById(R.id.recyclerMessages);
        edtMessage = findViewById(R.id.edtMessage);
        btnSend = findViewById(R.id.btnSend);

        // Nhận dữ liệu từ Intent
        conversationId = getIntent().getLongExtra("conversationId", -1);
        receiverId = getIntent().getLongExtra("receiverId", -1);
        receiverName = getIntent().getStringExtra("receiverName");
        currentUserId = SharedPrefManager.getInstance(this).getUserId();
        if (currentUserId <= 0) {
            String token = SharedPrefManager.getInstance(this).getToken();
            try {
                currentUserId = Long.parseLong(token.replace("Bearer", "").trim());
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        }

        txtReceiverName.setText(receiverName);

        apiService = RetrofitClient.getRetrofit(this).create(ApiService.class);

        messageList = new ArrayList<>();
        adapter = new MessageAdapter(this, messageList, currentUserId);
        recyclerMessages.setLayoutManager(new LinearLayoutManager(this));
        recyclerMessages.setAdapter(adapter);

        loadMessages();

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void loadMessages() {
        if (conversationId <= 0) {
            messageList.clear();
            adapter.notifyDataSetChanged();
            return;
        }
        String token = "Bearer " + SharedPrefManager.getInstance(this).getToken();
        apiService.getMessagesByConversation(conversationId, token).enqueue(new Callback<ApiResponse<List<MessageResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<MessageResponse>>> call, Response<ApiResponse<List<MessageResponse>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<MessageResponse>> apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        messageList.clear();
                        messageList.addAll(apiResponse.getData());
                        adapter.notifyDataSetChanged();
                        recyclerMessages.scrollToPosition(messageList.size() - 1);
                    } else {
                        Toast.makeText(ChatActivity.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ChatActivity.this, "Không tải được tin nhắn", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<MessageResponse>>> call, Throwable t) {
                Toast.makeText(ChatActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendMessage() {
        String content = edtMessage.getText().toString().trim();
        if (content.isEmpty()) return;

        String token = "Bearer " + SharedPrefManager.getInstance(this).getToken();
        MessageRequest request = new MessageRequest(receiverId, content);

        apiService.sendMessage(request, token).enqueue(new Callback<ApiResponse<MessageResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<MessageResponse>> call, Response<ApiResponse<MessageResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<MessageResponse> apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        edtMessage.setText("");
                        MessageResponse newMessage = apiResponse.getData();
                        if (newMessage != null) {
                            conversationId = newMessage.getConversationId() != null ? newMessage.getConversationId() : conversationId;
                            messageList.add(newMessage);
                            adapter.notifyItemInserted(messageList.size() - 1);
                            recyclerMessages.scrollToPosition(messageList.size() - 1);
                        } else {
                            loadMessages();
                        }
                    } else {
                        Toast.makeText(ChatActivity.this, apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ChatActivity.this, "Gửi tin nhắn thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<MessageResponse>> call, Throwable t) {
                Toast.makeText(ChatActivity.this, "Lỗi mạng khi gửi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
