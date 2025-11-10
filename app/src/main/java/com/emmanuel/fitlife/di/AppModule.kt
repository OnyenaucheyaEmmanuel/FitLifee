package com.emmanuel.fitlife.di

import android.content.Context
import androidx.room.Room
import com.emmanuel.fitlife.data.local.FitLifeDatabase
import com.emmanuel.fitlife.repo.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDb(@ApplicationContext ctx: Context): FitLifeDatabase =
        Room.databaseBuilder(ctx, FitLifeDatabase::class.java, "fitlife.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideExerciseRepo(db: FitLifeDatabase) = ExerciseRepository(db.exerciseDao())
    @Provides fun provideRoutineRepo(db: FitLifeDatabase) = RoutineRepository(db.routineDao())
    @Provides fun provideEquipmentRepo(db: FitLifeDatabase) = EquipmentRepository(db.equipmentDao())
    @Provides fun provideChecklistRepo(db: FitLifeDatabase) = ChecklistRepository(db.checklistDao())
    @Provides fun provideUserRepo(db: FitLifeDatabase) = UserRepository(db.userDao())
    @Provides fun provideLocationRepo(db: FitLifeDatabase) = LocationRepository(db.locationTagDao())
    @Provides fun provideExpenseRepo(db: FitLifeDatabase) = ExpenseRepository(db.expenseDao())
}
