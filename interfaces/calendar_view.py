import flet as ft
from datetime import datetime
from data.database import DatabaseManager

class CalendarNotesView(ft.UserControl):
    def __init__(self):
        super().__init__()
        self.db = DatabaseManager()
        self.selected_date = datetime.now().strftime("%Y-%m-%d")
        self.note_input = ft.TextField(
            label="Notas del día",
            multiline=True,
            min_lines=3,
            max_lines=5,
            border_color="white30",
            color="white",
            on_change=self.save_note
        )

    def build(self):
        return ft.Container(
            content=ft.Column([
                ft.Row([
                    ft.Icon(ft.Icons.EVENT_NOTE, color="white70"),
                    ft.Text("Calendario y Notas", size=18, weight="bold", color="white"),
                ]),
                ft.ElevatedButton(
                    "Seleccionar Fecha",
                    icon=ft.Icons.CALENDAR_MONTH,
                    on_click=lambda _: self.date_picker.pick_date(),
                    style=ft.ButtonStyle(color="white", bgcolor="white10")
                ),
                self.note_input,
            ], spacing=15),
            padding=20,
            bgcolor=ft.Colors.with_opacity(0.12, "white"),
            border_radius=25,
            blur=25,
            border=ft.border.all(1, "white10")
        )

    def did_mount(self):
        # Configuramos el DatePicker (Nativo de Flet para Android)
        self.date_picker = ft.DatePicker(
            on_change=self.change_date,
            first_date=datetime(2024, 1, 1),
            last_date=datetime(2030, 12, 31),
        )
        self.page.overlay.append(self.date_picker)
        self.load_note()
        self.page.update()

    def load_note(self):
        self.db.cursor.execute("SELECT content FROM notes WHERE date = ?", (self.selected_date,))
        res = self.db.cursor.fetchone()
        self.note_input.value = res[0] if res else ""
        self.note_input.label = f"Notas para: {self.selected_date}"
        self.update()

    def change_date(self, e):
        self.selected_date = e.control.value.strftime("%Y-%m-%d")
        self.load_note()

    def save_note(self, e):
        content = e.control.value
        self.db.cursor.execute(
            "INSERT OR REPLACE INTO notes (id, date, content) VALUES "
            "((SELECT id FROM notes WHERE date = ?), ?, ?)",
            (self.selected_date, self.selected_date, content)
        )
        self.db.conn.commit()