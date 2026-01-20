import WidgetKit
import SwiftUI
import SwiftData
import AppIntents

struct TaskWidgetEntry: TimelineEntry {
    let date: Date
    let tasks: [Task]
}

struct TaskWidgetProvider: TimelineProvider {
    func placeholder(in context: Context) -> TaskWidgetEntry {
        TaskWidgetEntry(date: Date(), tasks: [])
    }
    
    func getSnapshot(in context: Context, completion: @escaping (TaskWidgetEntry) -> Void) {
        let entry = TaskWidgetEntry(date: Date(), tasks: [])
        completion(entry)
    }
    
    func getTimeline(in context: Context, completion: @escaping (Timeline<TaskWidgetEntry>) -> Void) {
        Task {
            let container = try ModelContainer(for: Task.self)
            let context = ModelContext(container)
            let descriptor = FetchDescriptor<Task>(
                predicate: #Predicate { !$0.isCompleted },
                sortBy: [SortDescriptor(\.dueDate)]
            )
            let tasks = (try? context.fetch(descriptor)) ?? []
            
            let entry = TaskWidgetEntry(date: Date(), tasks: Array(tasks.prefix(6)))
            let timeline = Timeline(entries: [entry], policy: .after(Date().addingTimeInterval(1800)))
            completion(timeline)
        }
    }
}

struct TaskWidgetView: View {
    var entry: TaskWidgetEntry
    @Environment(\.widgetFamily) var family
    @State private var isVisible = false
    
    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("Today's Focus")
                    .font(.system(size: 28, weight: .bold))
                    .foregroundColor(.primary)
                
                Spacer()
                
                Link(destination: URL(string: "taskreminder://add")!) {
                    Image(systemName: "plus.circle.fill")
                        .font(.system(size: 24))
                        .foregroundColor(.blue)
                }
            }
            
            Text("\(entry.tasks.count) tasks")
                .font(.subheadline)
                .foregroundColor(.secondary)
            
            Divider()
            
            ForEach(Array(entry.tasks.prefix(taskLimit).enumerated()), id: \.element.id) { index, task in
                TaskRowView(task: task, index: index, isVisible: isVisible)
            }
            
            Spacer()
        }
        .padding()
        .containerBackground(.thinMaterial, for: .widget)
        .onAppear {
            isVisible = true
        }
    }
    
    var taskLimit: Int {
        switch family {
        case .systemLarge:
            return 4
        case .systemExtraLarge:
            return 6
        default:
            return 2
        }
    }
}

struct TaskRowView: View {
    let task: Task
    let index: Int
    let isVisible: Bool
    @State private var scale: CGFloat = 0.8
    @State private var opacity: Double = 0
    @State private var offset: CGFloat = 20
    
    var body: some View {
        HStack(spacing: 12) {
            Button(intent: CompleteTaskIntent(taskId: task.id.uuidString)) {
                Image(systemName: task.isCompleted ? "checkmark.circle.fill" : "circle")
                    .font(.system(size: 20))
                    .foregroundColor(task.isCompleted ? .green : .gray)
            }
            .buttonStyle(.plain)
            
            VStack(alignment: .leading, spacing: 4) {
                Text(task.title)
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundColor(.primary)
                
                HStack(spacing: 8) {
                    Text(priorityEmoji(task.priority))
                        .font(.system(size: 12))
                    
                    Text(task.category)
                        .font(.system(size: 12))
                        .foregroundColor(.secondary)
                    
                    if task.recurrence != nil {
                        Text("↻")
                            .font(.system(size: 12))
                            .foregroundColor(.cyan)
                    }
                }
            }
            
            Spacer()
        }
        .padding(.vertical, 4)
        .scaleEffect(scale)
        .opacity(opacity)
        .offset(y: offset)
        .onAppear {
            withAnimation(
                .spring(response: 0.5, dampingFraction: 0.7)
                .delay(Double(index) * 0.05)
            ) {
                scale = 1.0
                opacity = 1.0
                offset = 0
            }
        }
    }
    
    func priorityEmoji(_ priority: Priority) -> String {
        switch priority {
        case .high: return "🔴"
        case .medium: return "🟡"
        case .low: return "🟢"
        }
    }
}

struct TaskWidget: Widget {
    let kind: String = "TaskWidget"
    
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: TaskWidgetProvider()) { entry in
            TaskWidgetView(entry: entry)
        }
        .configurationDisplayName("Task Reminder")
        .description("View and complete your tasks")
        .supportedFamilies([.systemLarge, .systemExtraLarge])
    }
}

#Preview(as: .systemLarge) {
    TaskWidget()
} timeline: {
    TaskWidgetEntry(date: .now, tasks: [])
}
