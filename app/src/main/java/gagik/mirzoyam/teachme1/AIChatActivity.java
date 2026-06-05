package gagik.mirzoyam.teachme1;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

public class AIChatActivity extends BaseActivity {

    private RecyclerView rvChat;
    private EditText etMessage;
    private ImageView btnSend;
    private ChatAdapter adapter;
    private List<ChatMessage> messageList;
    private GenerativeModelFutures model;
    private boolean isGenerating = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_chat);

        rvChat = findViewById(R.id.rvChat);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSendMessage);
        View btnBack = findViewById(R.id.btnBackAI);

        messageList = new ArrayList<>();
        adapter = new ChatAdapter(messageList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rvChat.setLayoutManager(layoutManager);
        rvChat.setAdapter(adapter);

        String apiKey = "AIzaSyCHT2AFsvQuZBmCk58TN1CUKjVdg98pD3Y";
        
        GenerativeModel gm = new GenerativeModel("gemini-3.1-flash-lite", apiKey);
        model = GenerativeModelFutures.from(gm);

        btnSend.setOnClickListener(v -> sendMessage());
        btnBack.setOnClickListener(v -> finish());
        
        addMessage(getString(R.string.ai_coach_welcome), false);
    }

    private void sendMessage() {
        if (isGenerating) return;
        
        String message = etMessage.getText().toString().trim();
        if (message.isEmpty()) return;

        addMessage(message, true);
        etMessage.setText("");

        setGeneratingState(true);

        int typingIndex = messageList.size();
        addMessage(getString(R.string.ai_coach_typing), false);

        String systemInstruction = getString(R.string.ai_coach_system_instruction);
        Content content = new Content.Builder()
                .addText(systemInstruction + "\n\nUser: " + message)
                .build();

        ListenableFuture<GenerateContentResponse> response = model.generateContent(content);
        Executor mainExecutor = ContextCompat.getMainExecutor(this);

        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                runOnUiThread(() -> {
                    removeMessage(typingIndex);
                    setGeneratingState(false);
                    if (result != null && result.getText() != null) {
                        addMessage(result.getText().trim(), false);
                    }
                });
            }

            @Override
            public void onFailure(@NonNull Throwable t) {
                runOnUiThread(() -> {
                    removeMessage(typingIndex);
                    setGeneratingState(false);
                    addMessage(getString(R.string.ai_coach_error), false);
                });
            }
        }, mainExecutor);
    }

    private void setGeneratingState(boolean generating) {
        isGenerating = generating;
        btnSend.setAlpha(generating ? 0.5f : 1.0f);
        btnSend.setEnabled(!generating);
    }

    private void addMessage(String text, boolean isUser) {
        messageList.add(new ChatMessage(text, isUser));
        adapter.notifyItemInserted(messageList.size() - 1);
        rvChat.smoothScrollToPosition(messageList.size() - 1);
    }

    private void removeMessage(int index) {
        if (index >= 0 && index < messageList.size()) {
            messageList.remove(index);
            adapter.notifyItemRemoved(index);
        }
    }
}
