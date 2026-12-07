package ProyectoPOO;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;

public class Main extends Game {

    @Override
    public void create() {
        setScreen(new Menus(this));
    }

    @Override
    public void render() {
        // P en cualquier pantalla: entrar o salir de pantalla completa
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            alternarPantallaCompleta();
        }
        super.render();
    }

    private void alternarPantallaCompleta() {
        try {
            Graphics.DisplayMode modo = Gdx.graphics.getDisplayMode();
            if (Gdx.graphics.isFullscreen()) {
                // Ventana del tamaño del monitor (como al abrir el juego)
                Gdx.graphics.setWindowedMode(modo.width, modo.height);
            } else {
                Gdx.graphics.setFullscreenMode(modo);
            }
        } catch (Exception e) {
            System.out.println("No se pudo cambiar a pantalla completa: " + e.getMessage());
        }
    }
}