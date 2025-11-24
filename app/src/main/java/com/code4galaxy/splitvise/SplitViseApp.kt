package com.code4galaxy.splitvise

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * The main Application class for the SplitVise app.
 *
 * This class is annotated with `@HiltAndroidApp`, which triggers Hilt's code generation
 * and creates a dependency injection container that is attached to the application's lifecycle.
 * It serves as the entry point for the dependency graph.
 */
@HiltAndroidApp
class SplitViseApp : Application()