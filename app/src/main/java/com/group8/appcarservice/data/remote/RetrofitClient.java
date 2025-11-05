package com.group8.appcarservice.data.remote;

import android.content.Context;

import com.group8.appcarservice.data.local.LocalApiService;

public class RetrofitClient {

    private static LocalRetrofitStub retrofit;

    private RetrofitClient() {
    }

    public static LocalRetrofitStub getRetrofit(Context context) {
        if (retrofit == null) {
            retrofit = new LocalRetrofitStub(context.getApplicationContext());
        }
        return retrofit;
    }

    public static class LocalRetrofitStub {
        private final LocalApiService apiService;

        private LocalRetrofitStub(Context context) {
            this.apiService = new LocalApiService(context);
        }

        @SuppressWarnings("unchecked")
        public <T> T create(Class<T> serviceClass) {
            if (serviceClass == ApiService.class) {
                return (T) apiService;
            }
            throw new IllegalArgumentException("Unsupported service " + serviceClass.getName());
        }
    }
}
