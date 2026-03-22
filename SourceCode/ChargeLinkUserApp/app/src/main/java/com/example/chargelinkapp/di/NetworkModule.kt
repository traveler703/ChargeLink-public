package com.example.chargelinkapp.di

import com.example.chargelinkapp.data.api.FeedbackApiService
import com.example.chargelinkapp.data.api.OrderApiService
import com.example.chargelinkapp.data.api.PlanApiService
import com.example.chargelinkapp.data.api.StationApiService
import com.example.chargelinkapp.data.api.StationDetailApiService
import com.example.chargelinkapp.data.api.TaskApiService
import com.example.chargelinkapp.data.repository.FeedbackRepository
import com.example.chargelinkapp.data.repository.OrderRepository
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton


/**
 * 网络模块
 * 提供网络相关的依赖注入
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // 后端API基础URL
    // 注意：在Android模拟器上使用 10.0.2.2 访问宿主机的 localhost
    // 如果是真机，请使用开发机器的实际IP地址（如 192.168.x.x）
    private const val BASE_URL = "http://10.0.2.2:8080/"
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .create()
    }

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        gson: Gson
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideTaskApiService(retrofit: Retrofit): TaskApiService {
        return retrofit.create(TaskApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideUserApiService(retrofit: Retrofit): com.example.chargelinkapp.data.api.UserApiService {
        return retrofit.create(com.example.chargelinkapp.data.api.UserApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideRechargeOrderApiService(retrofit: Retrofit): com.example.chargelinkapp.data.api.RechargeOrderApiService {
        return retrofit.create(com.example.chargelinkapp.data.api.RechargeOrderApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideBatteryApiService(retrofit: Retrofit): com.example.chargelinkapp.data.api.BatteryApiService {
        return retrofit.create(com.example.chargelinkapp.data.api.BatteryApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideStationApiService(retrofit: Retrofit): StationApiService {
        return retrofit.create(StationApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideStationDetailApiService(retrofit: Retrofit): StationDetailApiService {
        return retrofit.create(StationDetailApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideFeedbackApiService(retrofit: Retrofit): FeedbackApiService {
        return retrofit.create(FeedbackApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideOrderApiService(retrofit: Retrofit): OrderApiService {
        return retrofit.create(OrderApiService::class.java)
    }

    @Provides
    @Singleton
    fun providePlanApiService(retrofit: Retrofit): PlanApiService {
        return retrofit.create(PlanApiService::class.java)
    }
    
    /**
     * 提供反馈仓库
     */
    @Provides
    @Singleton
    fun provideFeedbackRepository(apiService: FeedbackApiService): FeedbackRepository {
        return FeedbackRepository(apiService)
    }
    
    /**
     * 提供订单仓库
     */
    @Provides
    @Singleton
    fun provideOrderRepository(apiService: OrderApiService): OrderRepository {
        return OrderRepository(apiService)
    }
}
