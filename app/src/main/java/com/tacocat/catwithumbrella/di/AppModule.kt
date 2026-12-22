package com.tacocat.catwithumbrella.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.google.android.gms.location.LocationServices
import com.tacocat.catwithumbrella.BuildConfig
import com.tacocat.catwithumbrella.data.location.DefaultLocationRepository
import com.tacocat.catwithumbrella.data.location.LocationRepository
import com.tacocat.catwithumbrella.data.network.ApiInterface
import com.tacocat.catwithumbrella.data.weather.DefaultWeatherRepository
import com.tacocat.catwithumbrella.data.weather.WeatherRemoteDataSource
import com.tacocat.catwithumbrella.data.weather.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private val Context.locationDataStore by preferencesDataStore(name = "last_location")

@Module
@InstallIn(SingletonComponent::class)
interface AppModule {
    @Binds
    fun locationRepository(repository: DefaultLocationRepository): LocationRepository

    @Binds
    fun weatherRepository(repository: DefaultWeatherRepository): WeatherRepository

    companion object {
        @Provides
        fun clock(): Clock = Clock.systemDefaultZone()

        @Provides
        fun ioDispatcher() = Dispatchers.IO

        @Provides
        fun locationStore(@ApplicationContext context: Context) = context.locationDataStore

        @Provides
        fun locationClient(@ApplicationContext context: Context) =
            LocationServices.getFusedLocationProviderClient(context)

        @Provides
        @Singleton
        fun weatherApi(): ApiInterface = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/")
            .client(OkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiInterface::class.java)

        @Provides
        fun remote(api: ApiInterface) = WeatherRemoteDataSource(api, BuildConfig.OPENWEATHER_API_KEY)
    }
}
