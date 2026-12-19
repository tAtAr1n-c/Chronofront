package ru.itis.chronofront.client.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import ru.itis.chronofront.common.Unit;

import java.util.ArrayList;
import java.util.List;

public class SpriteAnimation {
    private final Image sheet;
    private final int WIDTH;
    private final int HEIGHT;
    private final int listRow;
    private final int framesCount;
    private final double fps;
    private final boolean loop;
    private final int anchorX;
    private final int footY;



    public SpriteAnimation(Image sheet, int WIDTH, int HEIGHT, int listRow, int framesCount, double fps, boolean loop, int anchorX, int footY) {
        this.sheet = sheet;
        this.WIDTH = WIDTH;
        this.HEIGHT = HEIGHT;
        this.listRow = listRow;
        this.framesCount = framesCount;
        this.fps = fps;
        this.loop = loop;
        this.anchorX = anchorX;
        this.footY = footY;
    }

    public int frameAt(double time){
        int frame = (int)(time * fps);
        if(loop){
            return frame % framesCount;
        }else{
            return Math.min(frame, framesCount - 1);
        }
    }

    public boolean isEnd(double time){
        if(!loop && time * fps >=framesCount){
            return true;
        }
        return false;
    }


    public void draw(GraphicsContext gc, double time, double x, double y, int scale, boolean flip){

        int frame = frameAt(time);
        double sx = frame * WIDTH;
        double sy = listRow * HEIGHT;
        double dx = x - anchorX * scale;
        double dy = y - footY * scale;

        if(flip){
            gc.save();
            gc.translate(x, y);
            gc.scale(-1, 1);
            gc.drawImage(sheet, sx, sy, WIDTH, HEIGHT, -anchorX * scale, -footY * scale, WIDTH * scale, HEIGHT * scale);
            gc.restore();
        }else{
            gc.drawImage(sheet, sx, sy, WIDTH, HEIGHT, dx, dy, WIDTH * scale, HEIGHT * scale);
        }
    }

}
