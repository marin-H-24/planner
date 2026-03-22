import flet as ft
from datetime import datetime
from data.database import DatabaseManager

class RemindersView(ft.UserControl):
    def __init__(self):
        super().__init__()
        self.db = DatabaseManager()
        self.water_count = 0
        self.dog_out = False
        self.load_data()

    def load_data(self):
        self.db.cursor.execute("SELECT count FROM reminders WHERE type='water'")
        res = self.cursor.fetchone()
        self.water_count = res[0] if res else 0
        
        self.db.cursor.execute("SELECT count FROM reminders WHERE type='dog'")
        res_dog = self.cursor.fetchone()
        self.dog_out = bool(res_dog[0]) if res_dog else False

    def build(self):
        return ft.Row(
            controls=[
                # Tarjeta de Agua
                self.create_reminder_card(
                    "Agua", 
                    f"{self.water_count}/8", 
                    ft.Icons.WATER_DROP, 
                    ft.Colors.BLUE_400,
                    self.add_water
                ),
                # Tarjeta de Perro
                self.create_reminder_card(
                    "Perro", 
                    "Paseado" if self.dog_out else "Pendiente", 
                    ft.Icons.PETS, 
                    ft.Colors.BROWN_400 if self.dog_out else ft.Colors.GREY_400,
                    self.toggle_dog
                ),
            ],
            alignment=ft.MainAxisAlignment.CENTER,
            spacing=15
        )

    def create_reminder_card(self, title, status, icon, color, action):
        return ft.Container(
            content=ft.Column([
                ft.Icon(icon, color=color, size=30),
                ft.Text(title, size=14, color="white70"),
                ft.Text(status, size=18, weight="bold", color="white"),
            ], horizontal_alignment="center"),
            bgcolor="white10",
            blur=15,
            border_radius=20,
            padding=15,
            expand=True,
            on_click=action,
            animate=ft.Animation(300, ft.AnimationCurve.DECELERATE),
        )

    def add_water(self, _):
        if self.water_count < 8:
            self.water_count += 1
            self.db.cursor.execute("INSERT OR REPLACE INTO reminders (id, type, count) VALUES (1, 'water', ?)", (self.water_count,))
            self.db.conn.commit()
            self.update()

    def toggle_dog(self, _):
        self.dog_out = not self.dog_out
        val = 1 if self.dog_out else 0
        self.db.cursor.execute("INSERT OR REPLACE INTO reminders (id, type, count) VALUES (2, 'dog', ?)", (val,))
        self.db.conn.commit()
        self.update()