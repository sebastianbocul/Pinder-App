package com.pinder.app.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.pinder.app.persistance.FirebaseReportRepository
import com.pinder.app.repository.ReportRepository
import com.pinder.app.viewmodels.ReportViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object ReportModules {
    @ActivityRetainedScoped
    @Provides
    fun reportRepository(auth: FirebaseAuth, database: DatabaseReference): ReportRepository =
            FirebaseReportRepository(database, auth.currentUser!!.uid)

    @ActivityRetainedScoped
    @Provides
    fun reportViewModel(reportRepository: ReportRepository) = ReportViewModel(reportRepository)
}
