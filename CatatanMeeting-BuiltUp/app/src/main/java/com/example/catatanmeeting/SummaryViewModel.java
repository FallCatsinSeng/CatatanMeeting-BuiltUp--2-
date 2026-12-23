package com.example.catatanmeeting;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SummaryViewModel extends ViewModel {
    static class Result {
        final String source, text;
        final boolean loading, success;

        Result(String source, String text, boolean loading, boolean success) {
            this.source = source;
            this.text = text;
            this.loading = loading;
            this.success = success;
        }
    }

    private final MutableLiveData<Result> state = new MutableLiveData<>();
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    LiveData<Result> result() { return state; }

    void summarize(String key, String discussion) {
        if (state.getValue() != null && state.getValue().loading) return;
        state.setValue(new Result(discussion, "AI sedang merangkum pembahasan…", true, false));
        worker.execute(() -> {
            try {
                String summary = OpenRouterClient.summarize(key, discussion);
                state.postValue(new Result(discussion, summary, false, true));
            } catch (IOException | RuntimeException e) {
                String message = e instanceof OpenRouterClient.SummaryException
                        ? e.getMessage() : "Gagal terhubung ke OpenRouter. Periksa internet lalu coba lagi.";
                state.postValue(new Result(discussion, message, false, false));
            }
        });
    }

    @Override protected void onCleared() {
        worker.shutdownNow();
    }
}
