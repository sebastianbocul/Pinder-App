package com.pinder.app.util

/** Tells when a known number of tasks has finished. */
abstract class MultiTaskHandler(private var tasksLeft: Int) {
    protected abstract fun onAllTasksCompleted()

    fun taskComplete() {
        tasksLeft--
        if (tasksLeft == 0) onAllTasksCompleted()
    }
}
