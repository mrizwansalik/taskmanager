import SwiftUI
import SwiftData

struct ContentView: View {
    @Environment(\.modelContext) private var modelContext
    @Query(sort: \Task.dueDate) private var tasks: [Task]
    @State private var showingAddTask = false
    @State private var isVisible = false
    
    var body: some View {
        NavigationStack {
            List {
                ForEach(Array(tasks.enumerated()), id: \.element.id) { index, task in
                    TaskListRow(task: task, index: index, isVisible: isVisible)
                }
            }
            .navigationTitle("Tasks")
            .toolbar {
                Button(action: { showingAddTask = true }) {
                    Image(systemName: "plus")
                }
            }
            .sheet(isPresented: $showingAddTask) {
                AddTaskView()
            }
            .onReceive(NotificationCenter.default.publisher(for: .showAddTask)) { _ in
                showingAddTask = true
            }
            .onAppear {
                isVisible = true
            }
        }
        .onAppear {
            TaskRepository.shared.setContext(modelContext)
        }
    }
}

struct TaskListRow: View {
    let task: Task
    let index: Int
    let isVisible: Bool
    @Environment(\.modelContext) private var modelContext
    @State private var scale: CGFloat = 0.8
    @State private var opacity: Double = 0
    @State private var offset: CGFloat = 30
    
    var body: some View {
        HStack {
            Button(action: { completeTask() }) {
                Image(systemName: task.isCompleted ? "checkmark.circle.fill" : "circle")
                    .foregroundColor(task.isCompleted ? .green : .gray)
            }
            .buttonStyle(.plain)
            
            VStack(alignment: .leading) {
                Text(task.title)
                    .font(.headline)
                
                HStack {
                    Text(task.category)
                        .font(.caption)
                        .foregroundColor(.secondary)
                    
                    if task.recurrence != nil {
                        Text("↻")
                            .font(.caption)
                            .foregroundColor(.cyan)
                    }
                }
            }
        }
        .scaleEffect(scale)
        .opacity(opacity)
        .offset(y: offset)
        .onAppear {
            withAnimation(
                .spring(response: 0.6, dampingFraction: 0.7)
                .delay(Double(index) * 0.05)
            ) {
                scale = 1.0
                opacity = 1.0
                offset = 0
            }
        }
    }
    
    func completeTask() {
        let generator = UIImpactFeedbackGenerator(style: .medium)
        generator.impactOccurred()
        TaskRepository.shared.completeTask(task)
    }
}

struct AddTaskView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.modelContext) private var modelContext
    
    @State private var title = ""
    @State private var description = ""
    @State private var category = ""
    @State private var priority: Priority = .medium
    @State private var dueDate = Date()
    @State private var recurrence: Recurrence?
    
    var body: some View {
        NavigationStack {
            Form {
                TextField("Title", text: $title)
                TextField("Description", text: $description)
                TextField("Category", text: $category)
                
                Picker("Priority", selection: $priority) {
                    Text("Low").tag(Priority.low)
                    Text("Medium").tag(Priority.medium)
                    Text("High").tag(Priority.high)
                }
                
                DatePicker("Due Date", selection: $dueDate)
                
                Picker("Recurrence", selection: $recurrence) {
                    Text("None").tag(nil as Recurrence?)
                    Text("Daily").tag(Recurrence.daily as Recurrence?)
                    Text("Weekly").tag(Recurrence.weekly as Recurrence?)
                }
            }
            .navigationTitle("New Task")
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Add") { addTask() }
                }
            }
        }
    }
    
    func addTask() {
        let task = Task(
            title: title,
            taskDescription: description,
            priority: priority,
            dueDate: dueDate,
            category: category,
            recurrence: recurrence
        )
        TaskRepository.shared.addTask(task)
        dismiss()
    }
}
