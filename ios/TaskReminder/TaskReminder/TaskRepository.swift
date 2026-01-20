import Foundation
import SwiftData

@MainActor
class TaskRepository {
    static let shared = TaskRepository()
    private var modelContext: ModelContext?
    
    func setContext(_ context: ModelContext) {
        self.modelContext = context
    }
    
    func fetchTasks() -> [Task] {
        guard let context = modelContext else { return [] }
        let descriptor = FetchDescriptor<Task>(sortBy: [SortDescriptor(\.dueDate)])
        return (try? context.fetch(descriptor)) ?? []
    }
    
    func completeTask(_ task: Task) {
        guard let context = modelContext else { return }
        task.isCompleted = true
        
        if let recurrence = task.recurrence {
            createRecurringTask(from: task, recurrence: recurrence)
        }
        
        try? context.save()
    }
    
    private func createRecurringTask(from task: Task, recurrence: Recurrence) {
        guard let context = modelContext else { return }
        
        let calendar = Calendar.current
        let nextDueDate: Date
        
        switch recurrence {
        case .daily:
            nextDueDate = calendar.date(byAdding: .day, value: 1, to: task.dueDate) ?? task.dueDate
        case .weekly:
            nextDueDate = calendar.date(byAdding: .weekOfYear, value: 1, to: task.dueDate) ?? task.dueDate
        }
        
        let newTask = Task(
            title: task.title,
            taskDescription: task.taskDescription,
            priority: task.priority,
            isCompleted: false,
            dueDate: nextDueDate,
            category: task.category,
            recurrence: task.recurrence,
            parentTaskId: task.id
        )
        
        context.insert(newTask)
        try? context.save()
    }
    
    func addTask(_ task: Task) {
        guard let context = modelContext else { return }
        context.insert(task)
        try? context.save()
    }
}
