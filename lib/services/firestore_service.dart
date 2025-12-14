import 'package:cloud_firestore/cloud_firestore.dart';
import '../models/task.dart';

class FirestoreService {
  final CollectionReference<Map<String, dynamic>> _tasksCollection =
      FirebaseFirestore.instance.collection('tasks');

  Map<String, dynamic> _toMap(Task task) {
    return {
      'title': task.title,
      'description': task.description,
      'dueDate': task.dueDate != null ? Timestamp.fromDate(task.dueDate!) : null,
      'priority': task.priority.name,
      'category': task.category.name,
      'isCompleted': task.isCompleted,
      'createdAt': Timestamp.fromDate(task.createdAt),
    };
  }

  Task _fromSnapshot(DocumentSnapshot<Map<String, dynamic>> doc) {
    final data = doc.data()!;
    return Task(
      id: doc.id,
      title: data['title'] as String,
      description: data['description'] as String?,
      dueDate: (data['dueDate'] as Timestamp?)?.toDate(),
      priority: TaskPriority.values.firstWhere(
        (e) => e.name == data['priority'],
        orElse: () => TaskPriority.medium,
      ),
      category: TaskCategory.values.firstWhere(
        (e) => e.name == data['category'],
        orElse: () => TaskCategory.personal,
      ),
      isCompleted: data['isCompleted'] as bool? ?? false,
      createdAt: (data['createdAt'] as Timestamp).toDate(),
    );
  }

  Future<void> createTask(Task task) async {
    await _tasksCollection.add(_toMap(task));
  }

  Future<Task?> getTask(String id) async {
    final snapshot = await _tasksCollection.doc(id).get();
    if (snapshot.exists) {
      return _fromSnapshot(snapshot);
    }
    return null;
  }

  Stream<List<Task>> getTasks() {
    return _tasksCollection
        .orderBy('createdAt', descending: true)
        .snapshots()
        .map((snapshot) => snapshot.docs.map(_fromSnapshot).toList());
  }

  Future<void> updateTask(Task task) async {
    await _tasksCollection.doc(task.id).update(_toMap(task));
  }

  Future<void> deleteTask(String id) async {
    await _tasksCollection.doc(id).delete();
  }

  Future<void> toggleTaskCompletion(String id, bool isCompleted) async {
    await _tasksCollection.doc(id).update({'isCompleted': isCompleted});
  }
}
