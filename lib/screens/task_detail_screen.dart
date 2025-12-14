import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:smart/services/firestore_service.dart';
import '../models/task.dart';
import '../widgets/priority_indicator.dart';
import '../widgets/category_chip.dart';
import 'add_edit_task_screen.dart';

class TaskDetailScreen extends StatefulWidget {
  final Task task;

  const TaskDetailScreen({super.key, required this.task});

  @override
  State<TaskDetailScreen> createState() => _TaskDetailScreenState();
}

class _TaskDetailScreenState extends State<TaskDetailScreen> {
  late Task _task;
  final _firestoreService = FirestoreService();

  @override
  void initState() {
    super.initState();
    _task = widget.task;
  }

  Future<void> _toggleCompletion() async {
    try {
      await _firestoreService.toggleTaskCompletion(
          _task.id!,
          !_task.isCompleted);
      setState(() {
        _task = _task.copyWith(isCompleted: !_task.isCompleted);
      });
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(
              _task.isCompleted ? 'Task completed!' : 'Task marked as pending',
            ),
          ),
        );
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('Error updating task: $e')),
        );
      }
    }
  }

  Future<void> _deleteTask() async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Delete Task'),
        content: const Text('Are you sure you want to delete this task?'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context, false),
            child: const Text('Cancel'),
          ),
          TextButton(
            onPressed: () => Navigator.pop(context, true),
            style: TextButton.styleFrom(foregroundColor: Colors.red),
            child: const Text('Delete'),
          ),
        ],
      ),
    );

    if (confirmed == true) {
      try {
        await _firestoreService.deleteTask(_task.id!);
        if (mounted) {
          Navigator.pop(context, true);
        }
      } catch (e) {
        if (mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(content: Text('Error deleting task: $e')),
          );
        }
      }
    }
  }

  Future<void> _editTask() async {
    final result = await Navigator.push(
      context,
      MaterialPageRoute(
        builder: (context) => AddEditTaskScreen(task: _task),
      ),
    );
    if (result == true) {
      final updatedTask = await _firestoreService.getTask(_task.id!);
      if (updatedTask != null) {
        setState(() => _task = updatedTask);
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final isOverdue = _task.dueDate != null &&
        !_task.isCompleted &&
        _task.dueDate!.isBefore(DateTime.now());

    return Scaffold(
      appBar: AppBar(
        title: const Text('Task Details'),
        actions: [
          IconButton(
            icon: const Icon(Icons.edit),
            onPressed: _editTask,
          ),
          IconButton(
            icon: const Icon(Icons.delete),
            onPressed: _deleteTask,
          ),
        ],
      ),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    children: [
                      Expanded(
                        child: Text(
                          _task.title,
                          style: theme.textTheme.headlineSmall?.copyWith(
                            decoration: _task.isCompleted
                                ? TextDecoration.lineThrough
                                : null,
                            color: _task.isCompleted
                                ? Colors.grey
                                : theme.colorScheme.onSurface,
                            fontWeight: FontWeight.bold,
                          ),
                        ),
                      ),
                      PriorityIndicator(priority: _task.priority),
                    ],
                  ),
                  const SizedBox(height: 16),
                  if (_task.description != null &&
                      _task.description!.isNotEmpty)
                    ...
                  [
                    Text(
                      'Description',
                      style: theme.textTheme.titleSmall?.copyWith(
                        fontWeight: FontWeight.bold,
                        color: theme.colorScheme.onSurfaceVariant,
                      ),
                    ),
                    const SizedBox(height: 8),
                    Text(
                      _task.description!,
                      style: theme.textTheme.bodyLarge,
                    ),
                    const SizedBox(height: 16),
                  ],
                  Row(
                    children: [
                      CategoryChip(category: _task.category),
                      const Spacer(),
                      if (_task.isCompleted)
                        Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 12,
                            vertical: 6,
                          ),
                          decoration: BoxDecoration(
                            color: Colors.green.withOpacity(0.1),
                            borderRadius: BorderRadius.circular(16),
                            border: Border.all(color: Colors.green),
                          ),
                          child: const Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              Icon(Icons.check_circle,
                                  size: 16, color: Colors.green),
                              SizedBox(width: 4),
                              Text(
                                'Completed',
                                style: TextStyle(
                                  fontSize: 12,
                                  fontWeight: FontWeight.bold,
                                  color: Colors.green,
                                ),
                              ),
                            ],
                          ),
                        ),
                    ],
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 16),
          Card(
            child: Column(
              children: [
                ListTile(
                  leading: const Icon(Icons.calendar_today),
                  title: const Text('Due Date'),
                  subtitle: Text(
                    _task.dueDate == null
                        ? 'No due date'
                        : DateFormat('EEEE, MMMM dd, yyyy')
                            .format(_task.dueDate!),
                    style: TextStyle(
                      color: isOverdue ? Colors.red : null,
                      fontWeight: isOverdue ? FontWeight.bold : null,
                    ),
                  ),
                  trailing: isOverdue
                      ? const Icon(Icons.warning, color: Colors.red)
                      : null,
                ),
                ListTile(
                  leading: const Icon(Icons.access_time),
                  title: const Text('Created'),
                  subtitle: Text(
                    DateFormat('MMMM dd, yyyy HH:mm').format(_task.createdAt),
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 24),
          SizedBox(
            width: double.infinity,
            child: ElevatedButton.icon(
              onPressed: _toggleCompletion,
              icon: Icon(
                _task.isCompleted ? Icons.undo : Icons.check_circle,
              ),
              label: Text(
                _task.isCompleted
                    ? 'Mark as Pending'
                    : 'Mark as Completed',
              ),
              style: ElevatedButton.styleFrom(
                padding: const EdgeInsets.symmetric(vertical: 16),
                backgroundColor: _task.isCompleted
                    ? Colors.orange
                    : Colors.green,
                foregroundColor: Colors.white,
              ),
            ),
          ),
        ],
      ),
    );
  }
}
