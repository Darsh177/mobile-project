import 'package:flutter/material.dart';
import 'package:smart/models/task.dart';

class CategoryChip extends StatelessWidget {
  final TaskCategory category;

  const CategoryChip({super.key, required this.category});

  @override
  Widget build(BuildContext context) {
    return Chip(
      label: Text(category.displayName),
      backgroundColor: _getCategoryColor(category).withOpacity(0.2),
      labelStyle: TextStyle(
        color: _getCategoryColor(category),
        fontWeight: FontWeight.bold,
      ),
      side: BorderSide.none,
    );
  }

  Color _getCategoryColor(TaskCategory category) {
    switch (category) {
      case TaskCategory.work:
        return Colors.blue;
      case TaskCategory.personal:
        return Colors.purple;
      case TaskCategory.shopping:
        return Colors.green;
      case TaskCategory.health:
        return Colors.red;
      case TaskCategory.other:
        return Colors.grey;
    }
  }
}
