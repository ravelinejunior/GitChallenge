package com.raveline.gitclonemindera.core.di

import javax.inject.Qualifier

/** Qualifier so we can inject the IO [kotlinx.coroutines.CoroutineDispatcher] and swap it in tests. */
@Retention(AnnotationRetention.BINARY)
@Qualifier
annotation class IoDispatcher
