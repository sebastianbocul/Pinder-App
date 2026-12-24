package com.pinder.app.di;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.pinder.app.persistance.ReportFirebase;
import com.pinder.app.repository.ReportRepository;
import com.pinder.app.viewmodels.ReportViewModel;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.components.ActivityRetainedComponent;
import dagger.hilt.android.scopes.ActivityRetainedScoped;

@Module
@InstallIn(ActivityRetainedComponent.class)
class ReportModules {
    @ActivityRetainedScoped
    @Provides
    public static ReportFirebase reportFirebase() {
        return new ReportFirebase(
                FirebaseDatabase.getInstance().getReference(),
                FirebaseAuth.getInstance().getCurrentUser().getUid());
    }

    @ActivityRetainedScoped
    @Provides
    public static ReportRepository reportRepository(ReportFirebase reportFirebase) {
        return new ReportRepository(reportFirebase);
    }

    @ActivityRetainedScoped
    @Provides
    public static ReportViewModel reportViewModel(ReportRepository reportRepository) {
        return new ReportViewModel(reportRepository);
    }
}
