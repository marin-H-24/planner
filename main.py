import flet as ft
from interfaces.main_screen import MainApp
from utils.helpers import AppAutomation

def main(page: ft.Page):
    # --- Configuración Estética de la Página ---
    page.title = "Orange Glass Planner"
    page.theme_mode = ft.ThemeMode.DARK
    page.padding = 0
    page.window_width = 400
    page.window_height = 800
    page.bgcolor = "#E65100"  # Fondo base para evitar parpadeos al cargar
    
    # --- Lógica de Automatización ---
    # Verifica si es un nuevo día y mueve datos al historial si es necesario
    automation = AppAutomation()
    automation.check_daily_reset()

    # --- Inicialización de la Interfaz ---
    # Cargamos el componente principal que orquestará el diseño Glassmorphism
    app_ui = MainApp(page)
    
    # Añadimos la interfaz a la página y actualizamos
    page.add(app_ui)
    page.update()

if _name_ == "__main__":
    # Ejecución de la aplicación
    ft.app(target=main)