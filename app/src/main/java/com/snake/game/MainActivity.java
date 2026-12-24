package com.snake.game;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.MotionEvent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.RectF;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.FrameLayout;
import android.widget.Button;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.view.Gravity;
import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends Activity {

    GameView game;
    TextView scoreText, bestText;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.rgb(7,17,13));
        root.setPadding(18,20,18,20);

        TextView title = new TextView(this);
        title.setText("🐍 SNAKE GAME");
        title.setTextColor(Color.rgb(85,255,131));
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        LinearLayout stats = new LinearLayout(this);
        stats.setGravity(Gravity.CENTER);

        scoreText = new TextView(this);
        bestText = new TextView(this);
        scoreText.setTextColor(Color.WHITE);
        bestText.setTextColor(Color.WHITE);
        scoreText.setTextSize(19);
        bestText.setTextSize(19);
        scoreText.setGravity(Gravity.CENTER);
        bestText.setGravity(Gravity.CENTER);

        stats.addView(scoreText,new LinearLayout.LayoutParams(0,90,1));
        stats.addView(bestText,new LinearLayout.LayoutParams(0,90,1));
        root.addView(stats);

        game = new GameView(this);
        root.addView(game,new LinearLayout.LayoutParams(
            -1,0,1));

        Button restart = new Button(this);
        restart.setText("JUGAR / REINICIAR");
        restart.setOnClickListener(v -> game.start());
        root.addView(restart);

        TextView controls = new TextView(this);
        controls.setText("▲\n◀       ▼       ▶");
        controls.setTextColor(Color.GREEN);
        controls.setTextSize(25);
        controls.setGravity(Gravity.CENTER);
        controls.setPadding(0,12,0,12);
        root.addView(controls);

        controls.setOnTouchListener((v,e) -> {
            if(e.getAction()==MotionEvent.ACTION_DOWN){
                float x=e.getX();
                float y=e.getY();
                float w=v.getWidth();
                float h=v.getHeight();
                if(y<h/2) game.direction(0,-1);
                else if(x<w/3) game.direction(-1,0);
                else if(x>2*w/3) game.direction(1,0);
                else game.direction(0,1);
            }
            return true;
        });

        setContentView(root);
        game.start();
    }

    class GameView extends View {

        Paint p = new Paint(3);
        ArrayList<int[]> snake = new ArrayList<>();
        Random random = new Random();
        int fx,fy,dx=1,dy=0;
        int score=0,best=0;
        int cell=20,cols=18,rows=18;
        boolean playing=true;
        long last=0;

        SharedPreferences prefs;

        GameView(Context c) {
            super(c);
            prefs=getSharedPreferences("snake",0);
            best=prefs.getInt("best",0);
            setLayerType(View.LAYER_TYPE_SOFTWARE,null);
        }

        void start(){
            snake.clear();
            snake.add(new int[]{8,9});
            snake.add(new int[]{7,9});
            snake.add(new int[]{6,9});
            dx=1;dy=0;
            score=0;
            playing=true;
            food();
            updateStats();
            invalidate();
        }

        void direction(int x,int y){
            if(x==-dx && y==-dy)return;
            dx=x;dy=y;
        }

        void food(){
            fx=random.nextInt(cols);
            fy=random.nextInt(rows);
        }

        void updateStats(){
            scoreText.setText("PUNTOS\n"+score);
            bestText.setText("RÉCORD\n"+best);
        }

        @Override
        protected void onDraw(Canvas c){
            super.onDraw(c);

            float side=Math.min(getWidth(),getHeight());
            float size=side/18f;
            float ox=(getWidth()-side)/2;
            float oy=(getHeight()-side)/2;

            p.setColor(Color.rgb(12,25,18));
            c.drawRect(ox,oy,ox+side,oy+side,p);

            p.setColor(Color.rgb(25,48,34));
            p.setStrokeWidth(1);

            for(int i=0;i<=18;i++){
                c.drawLine(ox+i*size,oy,ox+i*size,oy+side,p);
                c.drawLine(ox,oy+i*size,ox+side,oy+i*size,p);
            }

            p.setColor(Color.RED);
            c.drawCircle(ox+(fx+.5f)*size,
                oy+(fy+.5f)*size,size*.35f,p);

            for(int i=0;i<snake.size();i++){
                int[] s=snake.get(i);
                p.setColor(i==0?Color.rgb(170,255,70):
                    Color.rgb(45,220,100));
                c.drawRoundRect(
                    new RectF(ox+s[0]*size+2,
                    oy+s[1]*size+2,
                    ox+(s[0]+1)*size-2,
                    oy+(s[1]+1)*size-2),
                    size*.2f,size*.2f,p);
            }

            if(!playing){
                p.setColor(Color.WHITE);
                p.setTextSize(size*1.4f);
                p.setTextAlign(Paint.Align.CENTER);
                c.drawText("GAME OVER",
                    getWidth()/2f,getHeight()/2f,p);
            }
        }

        void update(){
            if(!playing)return;

            int hx=snake.get(0)[0]+dx;
            int hy=snake.get(0)[1]+dy;

            boolean eat=hx==fx && hy==fy;
            int limit=eat?snake.size():snake.size()-1;

            if(hx<0||hy<0||hx>=cols||hy>=rows){
                playing=false;
                return;
            }

            for(int i=0;i<limit;i++){
                int[] s=snake.get(i);
                if(s[0]==hx&&s[1]==hy){
                    playing=false;
                    return;
                }
            }

            snake.add(0,new int[]{hx,hy});

            if(eat){
                score+=10;
                if(score>best){
                    best=score;
                    prefs.edit().putInt("best",best).apply();
                }
                food();
                updateStats();
            }else{
                snake.remove(snake.size()-1);
            }
        }

        @Override
        public void computeScroll(){super.computeScroll();}

        @Override
        protected void onAttachedToWindow(){
            super.onAttachedToWindow();
            post(new Runnable(){
                @Override public void run(){
                    if(!isAttachedToWindow())return;
                    long now=System.currentTimeMillis();
                    if(now-last>=130){
                        if(playing)update();
                        last=now;
                        invalidate();
                    }
                    postDelayed(this,30);
                }
            });
        }
    }
}
