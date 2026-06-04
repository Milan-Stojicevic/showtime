package rs.edu.raf.rma.movies.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import rs.edu.raf.rma.movies.data.MovieRepositoryImpl
import rs.edu.raf.rma.movies.domain.MovieRepository
import rs.edu.raf.rma.movies.ui.detail.MovieDetailViewModel
import rs.edu.raf.rma.movies.ui.list.MoviesListViewModel

val moviesModule = module {
    single<MovieRepository> {
        MovieRepositoryImpl(api = get(), dao = get<rs.edu.raf.rma.core.db.AppDatabase>().movieDao())
    }
    viewModelOf(::MoviesListViewModel)
    viewModelOf(::MovieDetailViewModel)
}
