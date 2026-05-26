package com.example.taskboard.web

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

@RestController
@RequestMapping("/api/tasks")
class TaskController {
    private val sequence = AtomicLong(3)
    private val tasks = ConcurrentHashMap<Long, TaskResponse>(
        mapOf(
            1L to TaskResponse(1, "Design API contract", TaskStatus.DONE, Instant.now()),
            2L to TaskResponse(2, "Build controller", TaskStatus.DOING, Instant.now()),
            3L to TaskResponse(3, "Write README", TaskStatus.TODO, Instant.now()),
        ),
    )

    @GetMapping
    fun list(): List<TaskResponse> =
        tasks.values.sortedWith(compareBy<TaskResponse> { it.status }.thenBy { it.id })

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: CreateTaskRequest): TaskResponse {
        val id = sequence.incrementAndGet()
        val task = TaskResponse(
            id = id,
            title = request.title.trim(),
            status = TaskStatus.TODO,
            createdAt = Instant.now(),
        )
        tasks[id] = task
        return task
    }

    @PatchMapping("/{id}")
    fun updateStatus(
        @PathVariable id: Long,
        @RequestBody request: UpdateTaskStatusRequest,
    ): TaskResponse {
        val current = tasks[id] ?: throw notFound(id)
        val updated = current.copy(status = request.status)
        tasks[id] = updated
        return updated
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        if (tasks.remove(id) == null) {
            throw notFound(id)
        }
        return ResponseEntity.noContent().build()
    }

    private fun notFound(id: Long) =
        ResponseStatusException(HttpStatus.NOT_FOUND, "Task $id was not found.")
}

enum class TaskStatus {
    TODO,
    DOING,
    DONE,
}

data class TaskResponse(
    val id: Long,
    val title: String,
    val status: TaskStatus,
    val createdAt: Instant,
)

data class CreateTaskRequest(
    @field:NotBlank val title: String,
)

data class UpdateTaskStatusRequest(
    val status: TaskStatus,
)
