package rs.edu.raf.rma.auth.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import rs.edu.raf.rma.auth.data.AuthRepositoryImpl
import rs.edu.raf.rma.auth.domain.AuthRepository
import rs.edu.raf.rma.auth.ui.login.LoginViewModel
import rs.edu.raf.rma.auth.ui.register.RegisterViewModel

val authFeatureModule = module {
    single<AuthRepository> { AuthRepositoryImpl(api = get(), authStore = get()) }
    viewModelOf(::LoginViewModel)
    viewModelOf(::RegisterViewModel)
}
