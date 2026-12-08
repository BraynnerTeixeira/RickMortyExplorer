package br.com.rickmortyexplorer

import android.app.Application
import br.com.rickmortyexplorer.di.databaseModule
import br.com.rickmortyexplorer.di.favoritesModule
import br.com.rickmortyexplorer.di.networkModule
import br.com.rickmortyexplorer.di.useCaseModule
import br.com.rickmortyexplorer.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class RickMortyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@RickMortyApplication)
            modules(networkModule, databaseModule, favoritesModule, useCaseModule, viewModelModule)
        }
    }
}
