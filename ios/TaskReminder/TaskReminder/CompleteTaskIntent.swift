import AppIntents
import SwiftData
import UIKit

struct CompleteTaskIntent: AppIntent {
    static var title: LocalizedStringResource = "Complete Task"
    
    @Parameter(title: "Task ID")
    var taskId: String
    
    init() {}
    
    init(taskId: String) {
        self.taskId = taskId
    }
    
    func perform() async throws -> some IntentResult {
        let generator = UIImpactFeedbackGenerator(style: .medium)
        generator.impactOccurred()
        
        let container = try ModelContainer(for: Task.self)
        let context = ModelContext(container)
        
        guard let uuid = UUID(uuidString: taskId) else {
            return .result()
        }
        
        let descriptor = FetchDescriptor<Task>(predicate: #Predicate { $0.id == uuid })
        guard let task = try? context.fetch(descriptor).first else {
            return .result()
        }
        
        task.isCompleted = true
        
        if let recurrence = task.recurrence {
            createRecurringTask(from: task, recurrence: recurrence, context: context)
        }
        
        try? context.save()
        return .result()
    }
    
    private func createRecurringTask(from task: Task, recurrence: Recurrence, context: ModelContext) {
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
            dueDate: nextDueDate,
            category: task.category,
            recurrence: task.recurrence,
            parentTaskId: task.id
        )
        
        context.insert(newTask)
    }
}
