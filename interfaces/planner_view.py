import flet as ft
from data.database import DatabaseManager

class PlannerView(ft.UserControl):
    def __init__(self):
        super().__init__()
        self.db = DatabaseManager()
        self.task_input = ft.TextField(
            hint_text="Nueva tarea...",
            border_color="#FFB74D",
            color="white",
            cursor_color="white",
            expand=True
        )

    def build(self):
        self.tasks_container = ft.Column(spacing=10)
        self.load_tasks()

        return ft.Container(
            content=ft.Column([
                ft.Row([
                    self.task_input,
                    ft.IconButton(
                        icon=ft.Icons.ADD_CIRCLE_OUTLINE,
                        icon_color="white",
                        on_click=self.add_task
                    )
                ]),
                ft.Divider(color="white24"),
                self.tasks_container
            ]),
            padding=20,
            bgcolor=ft.Colors.with_opacity(0.1, "white"),
            border_radius=20,
            blur=20
        )

    def load_tasks(self):
        self.tasks_container.controls.clear()
        self.db.cursor.execute("SELECT id, task, completed FROM planner")
        for row in self.db.cursor.fetchall():
            self.tasks_container.controls.append(self.create_task_item(row[0], row[1], row[2]))
        self.update()

    def create_task_item(self, task_id, text, completed):
        return ft.Container(
            content=ft.Row([
                ft.Checkbox(
                    value=bool(completed),
                    fill_color="#FF9800",
                    on_change=lambda e: self.toggle_task(task_id, e.control.value)
                ),
                ft.Text(text, color="white", size=16, expand=True, 
                        spans=[ft.TextSpan(style=ft.TextStyle(decoration=ft.TextDecoration.LINE_THROUGH)) if completed else None]),
                ft.IconButton(ft.Icons.DELETE_OUTLINE, icon_color="white54", 
                              on_click=lambda _: self.delete_task(task_id))
            ]),
            bgcolor="white10",
            padding=5,
            border_radius=12
        )

    def add_task(self, _):
        if self.task_input.value:
            self.db.cursor.execute("INSERT INTO planner (task, completed) VALUES (?, ?)", 
                                   (self.task_input.value, 0))
            self.db.conn.commit()
            self.task_input.value = ""
            self.load_tasks()

    def toggle_task(self, task_id, value):
        self.db.cursor.execute("UPDATE planner SET completed = ? WHERE id = ?", (int(value), task_id))
        self.db.conn.commit()
        self.load_tasks()

    def delete_task(self, task_id):
        self.db.cursor.execute("DELETE FROM planner WHERE id = ?", (task_id,))
        self.db.conn.commit()
        self.load_tasks()