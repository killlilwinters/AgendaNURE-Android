package com.maksymhorobets.agendanure.di

import androidx.room.Room
import com.maksymhorobets.agendanure.data.local.AppDatabase
import com.maksymhorobets.agendanure.data.local.CachesManager
import com.maksymhorobets.agendanure.data.local.FileCachesManager
import com.maksymhorobets.agendanure.data.network.NureApi
import com.maksymhorobets.agendanure.data.repository.LiveLessonLinkRepository
import com.maksymhorobets.agendanure.data.repository.LiveNureRepository
import com.maksymhorobets.agendanure.domain.repository.LessonLinkRepository
import com.maksymhorobets.agendanure.domain.repository.NextEventTracker
import com.maksymhorobets.agendanure.domain.repository.NureRepository
import com.maksymhorobets.agendanure.ui.agenda.AgendaViewModel
import com.maksymhorobets.agendanure.ui.main.MainViewModel
import com.maksymhorobets.agendanure.ui.savedgroups.AddGroupViewModel
import com.maksymhorobets.agendanure.ui.savedgroups.GroupSubjectsViewModel
import com.maksymhorobets.agendanure.ui.savedgroups.SavedGroupListViewModel
import com.maksymhorobets.agendanure.ui.settings.SettingsViewModel
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

val appModule = module {
    
    // JSON Serialization
    single { 
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }
    
    // Networking
    single {
        val logging = HttpLoggingInterceptor()
        logging.level = HttpLoggingInterceptor.Level.BODY
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }
    
    single {
        val contentType = "application/json".toMediaType()
        Retrofit.Builder()
            .baseUrl("https://sh.mindenit.org/api/")
            .client(get())
            .addConverterFactory(get<Json>().asConverterFactory(contentType))
            .build()
    }
    
    single { get<Retrofit>().create(NureApi::class.java) }
    
    // Database
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "agenda_nure_db"
        ).build()
    }
    
    single { get<AppDatabase>().lessonLinkDao() }
    
    // Caches Manager
    single<CachesManager> { FileCachesManager(androidContext(), get()) }
    
    // Repositories
    single<NureRepository> { LiveNureRepository(get(), get()) }
    single<LessonLinkRepository> { LiveLessonLinkRepository(get()) }
    
    // Settings SettingsStore
    single { com.maksymhorobets.agendanure.data.local.SettingsStore(androidContext(), get()) }
    
    // Tracker
    single<NextEventTracker> { com.maksymhorobets.agendanure.data.repository.LiveNextEventTracker() }
    
    // ViewModels
    viewModelOf(::MainViewModel)
    viewModelOf(::AgendaViewModel)
    viewModelOf(::SavedGroupListViewModel)
    viewModelOf(::GroupSubjectsViewModel)
    viewModelOf(::AddGroupViewModel)
    viewModelOf(::SettingsViewModel)
}
