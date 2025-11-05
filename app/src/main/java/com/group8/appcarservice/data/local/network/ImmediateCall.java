package com.group8.appcarservice.data.local.network;

import androidx.annotation.NonNull;

import java.io.IOException;

import okhttp3.Request;
import okio.Timeout;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * A retrofit2.Call implementation that immediately returns a prepared response.
 */
public class ImmediateCall<T> implements Call<T> {

    private final Response<T> response;
    private final Throwable failure;
    private boolean executed;
    private boolean canceled;

    private ImmediateCall(Response<T> response, Throwable failure) {
        this.response = response;
        this.failure = failure;
    }

    public static <T> ImmediateCall<T> success(T body) {
        return new ImmediateCall<>(Response.success(body), null);
    }

    public static <T> ImmediateCall<T> failure(Throwable throwable) {
        return new ImmediateCall<>(null, throwable);
    }

    @Override
    public Response<T> execute() throws IOException {
        executed = true;
        if (failure != null) {
            if (failure instanceof IOException) {
                throw (IOException) failure;
            }
            throw new IOException(failure);
        }
        return response;
    }

    @Override
    public void enqueue(@NonNull Callback<T> callback) {
        executed = true;
        if (canceled) {
            callback.onFailure(this, new IOException("Canceled"));
            return;
        }
        if (failure != null) {
            callback.onFailure(this, failure);
        } else {
            callback.onResponse(this, response);
        }
    }

    @Override
    public boolean isExecuted() {
        return executed;
    }

    @Override
    public void cancel() {
        canceled = true;
    }

    @Override
    public boolean isCanceled() {
        return canceled;
    }

    @Override
    public Call<T> clone() {
        return new ImmediateCall<>(response, failure);
    }

    @Override
    public Request request() {
        // Return a dummy request for compatibility
        return new Request.Builder()
                .url("http://localhost/offline")
                .build();
    }

    @Override
    public Timeout timeout() {
        return Timeout.NONE;
    }
}
