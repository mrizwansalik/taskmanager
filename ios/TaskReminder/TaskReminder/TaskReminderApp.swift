import SwiftUI
import SwiftData

@main
struct TaskReminderApp: App {
    var sharedModelContainer: ModelContainer = {
        let schema = Schema([Task.self])
        let modelConfiguration = ModelConfiguration(schema: schema, isStoredInMemoryOnly: false)
        
        do {
            return try ModelContainer(for: schema, configurations: [modelConfiguration])
        } catch {
            fatalError("Could not create ModelContainer: \(error)")
        }
    }()
    
    var body: some Scene {
        WindowGroup {
            ContentView()
                .onOpenURL { url in
                    handleDeepLink(url)
                }
        }
        .modelContainer(sharedModelContainer)
    }
    
    func handleDeepLink(_ url: URL) {
        if url.scheme == "taskreminder", url.host == "add" {
            NotificationCenter.default.post(name: .showAddTask, object: nil)
        }
    }
}

extension Notification.Name {
    static let showAddTask = Notification.Name("showAddTask")
}
