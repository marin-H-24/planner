import flet as ft
import json 
import datetime

class MainApp(ft.UserControl):
    def __init__(self, page):
        super().__init__()
        self.page = page

    def build(self):
        # Contenedor de Fondo (Gradiente Naranja)
        return ft.Container(
            content=ft.Column(
                controls=[
                    self.header_section(),
                    self.glass_card("📅 Calendario y Notas", ft.Icons.CALENDAR_MONTH),
                    self.glass_card("✅ Planner Diario", ft.Icons.CHECKLIST_ROUNDED),
                    self.reminder_row(),
                    self.quote_section(),
                ],
                scroll=ft.ScrollMode.HIDDEN,
                spacing=20,
            ),
            expand=True,
            padding=20,
            gradient=ft.LinearGradient(
                begin=ft.alignment.top_center,
                end=ft.alignment.bottom_center,
                colors=["#FF9800", "#E65100"], # Naranja brillante a profundo
            ),
        )

    def glass_card(self, title, icon):
        """Crea una tarjeta con efecto Glassmorphism"""
        return ft.Container(
            content=ft.ListTile(
                leading=ft.Icon(icon, color=ft.Colors.WHITE, size=30),
                title=ft.Text(title, color=ft.Colors.WHITE, weight=ft.FontWeight.BOLD),
                on_click=lambda _: print(f"Abriendo {title}"),
            ),
            bgcolor=ft.Colors.with_opacity(0.15, ft.Colors.WHITE), # Transparencia blanca
            blur=ft.Blur(15, 15, ft.BlurStyle.OUTER), # Efecto de desenfoque
            border_radius=20,
            border=ft.border.all(1, ft.Colors.with_opacity(0.2, ft.Colors.WHITE)),
            padding=10,
        )

    def header_section(self):
        return ft.Row(
            controls=[
                ft.Text("Mi Día", size=32, weight="bold", color="white"),
                ft.Icon(ft.Icons.WB_SUNNY_ROUNDED, color="yellow"),
            ],
            alignment=ft.MainAxisAlignment.SPACE_BETWEEN,
        )

    def reminder_row(self):
        """Sección estética para Agua y Perro"""
        return ft.Row(
            controls=[
                self.mini_glass_card("💧 Agua", "8/8", ft.Colors.BLUE_200),
                self.mini_glass_card("🐕 Perro", "Listo", ft.Colors.BROWN_200),
            ],
            spacing=10,
        )

    def mini_glass_card(self, label, status, icon_color):
        return ft.Container(
            content=ft.Column(
                [
                    ft.Text(label, size=12, color="white70"),
                    ft.Text(status, size=18, weight="bold", color="white"),
                ],
                horizontal_alignment=ft.CrossAxisAlignment.CENTER,
            ),
            bgcolor=ft.Colors.with_opacity(0.1, ft.Colors.WHITE),
            blur=10,
            border_radius=15,
            padding=15,
            expand=True,
        )


    def quote_section(self):
    """Obtiene la frase del día y la muestra con estilo Glassmorphism"""
    day_of_year = datetime.datetime.now().timetuple().tm_yday
    
    try:
        with open("data/quotes.json", "r", encoding="utf-8") as f:
            quotes = json.load(f)
            # Buscamos la frase del día, si no existe, damos una por defecto
            daily_quote = quotes.get(str(day_of_year), "Haz que hoy valga la pena.")
    except (FileNotFoundError, json.JSONDecodeError):
        daily_quote = "El primer paso no te lleva a donde quieres, pero te saca de donde estás."

    return ft.Container(
        content=ft.Column([
            ft.Icon(ft.Icons.FORMAT_QUOTE_ROUNDED, color="white60", size=30),
            ft.Text(
                daily_quote,
                size=16,
                italic=True,
                color="white",
                text_align=ft.TextAlign.CENTER,
                weight=ft.FontWeight.W_300,
            ),
            ft.Text(
                f"— Inspiración para el día {day_of_year} —",
                size=10,
                color="white54",
                uppercase=True,
                letter_spacing=1.5
            )
        ], horizontal_alignment=ft.CrossAxisAlignment.CENTER),
        alignment=ft.alignment.center,
        padding=30,
        margin=ft.margin.only(top=10, bottom=20),
        bgcolor=ft.Colors.with_opacity(0.05, "black"), # Sombra sutil para lectura
        border_radius=20,
    )    