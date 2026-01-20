import Foundation
import SwiftData

@Model
final class Task {
    @Attribute(.unique) var id: UUID
    var title: String
    var taskDescription: String
    var priority: Priority
    var isCompleted: Bool
    var dueDate: Date
    var category: String
    var recurrence: Recurrence?
    var parentTaskId: UUID?
    
    init(id: UUID = UUID(), title: String, taskDescription: String, priority: Priority, isCompleted: Bool = false, dueDate: Date, category: String, recurrence: Recurrence? = nil, parentTaskId: UUID? = nil) {
        self.id = id
        self.title = title
        self.taskDescription = taskDescription
        self.priority = priority
        self.isCompleted = isCompleted
        self.dueDate = dueDate
        self.category = category
        self.recurrence = recurrence
        self.parentTaskId = parentTaskId
    }
}

enum Priority: String, Codable {
    case low = "LOW"
    case medium = "MEDIUM"
    case high = "HIGH"
}

enum Recurrence: String, Codable {
    case daily = "DAILY"
    case weekly = "WEEKLY"
}
