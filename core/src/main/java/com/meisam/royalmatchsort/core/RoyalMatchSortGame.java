package com.meisam.royalmatchsort.core;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class RoyalMatchSortGame extends ApplicationAdapter {
    private static final float W=480,H=854;
    private static final Color BG=new Color(.09f,.12f,.21f,1), PANEL=new Color(.16f,.21f,.33f,1), GOLD=new Color(1f,.78f,.30f,1);
    private static final Color[] COLORS={new Color(.95f,.38f,.42f,1),new Color(.25f,.68f,.91f,1),new Color(.35f,.78f,.52f,1),new Color(.68f,.48f,.88f,1),new Color(1f,.61f,.25f,1),new Color(.91f,.72f,.28f,1)};
    private enum Screen{HOME,MODES,LEVELS,PLAY,RESULT,SHOP}
    private Screen screen=Screen.HOME;
    private ShapeRenderer shapes;
    private boolean shapeActive=false;
    private SpriteBatch batch;
    private BitmapFont font;
    private GlyphLayout layout;
    private OrthographicCamera camera;
    private FitViewport viewport;
    private SaveManager save;
    private TileBoard board;
    private int level=1;
    private boolean victory;
    private String resultText="";
    private long shuffleSeed=20;

    @Override public void create(){
        shapes=new ShapeRenderer(); batch=new SpriteBatch(); font=new BitmapFont(); font.getData().setScale(1.2f); layout=new GlyphLayout();
        camera=new OrthographicCamera(); viewport=new FitViewport(W,H,camera); viewport.apply();
        camera.position.set(W/2,H/2,0); camera.update(); batch.setProjectionMatrix(camera.combined);
        save=new SaveManager(); Gdx.input.setCatchKey(Input.Keys.BACK,true);
        Gdx.input.setInputProcessor(new InputAdapter(){
            @Override public boolean touchDown(int sx,int sy,int pointer,int button){
                Vector3 p=new Vector3(sx,sy,0); viewport.unproject(p); touch(p.x,p.y); return true;
            }
            @Override public boolean keyDown(int key){
                if(key==Input.Keys.BACK){ if(screen==Screen.PLAY)screen=Screen.LEVELS; else if(screen==Screen.RESULT||screen==Screen.LEVELS||screen==Screen.MODES||screen==Screen.SHOP)screen=Screen.HOME; else return false; return true;} return false;
            }
        });
    }

    @Override public void render(){
        save.restoreLives(); Gdx.gl.glClearColor(BG.r,BG.g,BG.b,1); Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update(); shapes.setProjectionMatrix(camera.combined); batch.setProjectionMatrix(camera.combined);
        switch(screen){case HOME:home();break;case MODES:modes();break;case LEVELS:levels();break;case PLAY:game();break;case RESULT:result();break;case SHOP:shop();}
    }

    private void beginShapes(){ if(!shapeActive){shapes.begin(ShapeRenderer.ShapeType.Filled);shapeActive=true;} }
    private void endShapes(){ if(shapeActive){shapes.end();shapeActive=false;} }
    private void rect(float x,float y,float w,float h,Color c){shapes.setColor(c);shapes.rect(x,y,w,h);}
    private void circle(float x,float y,float r,Color c){shapes.setColor(c);shapes.circle(x,y,r,24);}
    private void text(String s,float x,float y,float scale,Color c){
        boolean resume=shapeActive; if(resume)endShapes(); font.getData().setScale(scale); font.setColor(c); batch.begin(); font.draw(batch,s,x,y); batch.end(); if(resume)beginShapes();
    }
    private void center(String s,float cx,float y,float scale,Color c){
        font.getData().setScale(scale); layout.setText(font,s); text(s,cx-layout.width/2,y,scale,c);
    }
    private void panel(float x,float y,float w,float h){rect(x+3,y-4,w,h,new Color(.03f,.05f,.10f,.7f));rect(x,y,w,h,PANEL);}
    private void button(String s,float x,float y,float w,float h,Color c){
        rect(x+2,y-5,w,h,new Color(.03f,.05f,.10f,.7f));rect(x,y,w,h,c);center(s,x+w/2,y+h/2-5,1.05f,Color.WHITE);
    }
    private void top(String s){
        rect(0,790,W,64,new Color(.06f,.08f,.15f,1));center(s,240,817,1.35f,GOLD);
    }

    private void home(){
        shapes.begin(ShapeRenderer.ShapeType.Filled);rect(0,0,W,H,BG);circle(240,650,150,new Color(.18f,.25f,.40f,1));
        for(int i=0;i<6;i++)circle(145+i*38,655+(i%2)*24,18,COLORS[i]);shapes.end();
        center("ROYAL MATCH",240,590,2f,GOLD);center("& SORT",240,545,2f,Color.WHITE);
        center("TILE PUZZLE ADVENTURE",240,490,.9f,new Color(.78f,.84f,.95f,1));
        shapes.begin(ShapeRenderer.ShapeType.Filled);button("PLAY",70,350,340,76,new Color(.18f,.62f,.45f,1));
        button("SHOP",70,245,160,60,new Color(.27f,.39f,.61f,1));button("SETTINGS",250,245,160,60,new Color(.27f,.39f,.61f,1));shapes.end();
        center("COINS  "+save.coins,240,160,1.1f,GOLD);center("LIVES  "+save.lives+"/5",240,125,1,Color.WHITE);
        center("PHASE 1  •  TILE MATCH",240,55,.8f,new Color(.62f,.70f,.84f,1));
    }

    private void modes(){
        top("CHOOSE GAME MODE");shapes.begin(ShapeRenderer.ShapeType.Filled);
        panel(35,490,410,150);button("TILE MATCH",65,535,350,68,new Color(.19f,.61f,.46f,1));
        panel(35,285,410,150);button("SHELF SORT",65,330,350,68,new Color(.32f,.37f,.55f,1));shapes.end();
        center("Triple-match tiles",240,505,.9f,Color.WHITE);center("Coming in Phase 3",240,300,.95f,new Color(.76f,.80f,.88f,1));center("BACK",240,100,1,GOLD);
    }

    private void levels(){
        top("TILE MATCH  •  LEVELS");center("Choose your level",240,752,1,Color.WHITE);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for(int i=1;i<=20;i++){
            int col=(i-1)%4,row=(i-1)/4;float x=38+col*103,y=625-row*105;
            boolean open=i<=save.unlockedLevel;rect(x,y-5,82,76,new Color(.03f,.05f,.1f,.7f));
            rect(x,y,82,76,open?new Color(.20f,.56f,.44f,1):new Color(.25f,.29f,.39f,1));
            shapes.end();center(open?String.valueOf(i):"LOCK",x+41,y+30,open?1.3f:.7f,Color.WHITE);shapes.begin(ShapeRenderer.ShapeType.Filled);
        }
        button("BACK",140,55,200,58,new Color(.30f,.37f,.52f,1));shapes.end();
        center("COINS  "+save.coins+"     LIVES  "+save.lives,240,735,.85f,GOLD);
    }

    private void game(){
        top("LEVEL "+level);center("MATCH 3 IDENTICAL TILES",240,760,.82f,new Color(.8f,.86f,.96f,1));
        shapes.begin(ShapeRenderer.ShapeType.Filled);panel(22,345,436,370);
        for(int i=0;i<board.tiles.length;i++){
            TileBoard.Tile t=board.tiles[i];if(!t.present)continue;
            int row=i/6,col=i%6;float x=31+col*70,y=646-row*59;
            rect(x+2,y-4,62,54,new Color(.03f,.05f,.1f,.65f));rect(x,y,62,54,COLORS[t.kind]);
            circle(x+31,y+28,13,new Color(1,1,1,.22f));
            shapes.end();center(String.valueOf((char)('A'+t.kind)),x+31,y+22,1,Color.WHITE);shapes.begin(ShapeRenderer.ShapeType.Filled);
            if(t.iceHits>0){circle(x+52,y+44,10,new Color(.65f,.88f,1,1));shapes.end();center(String.valueOf(t.iceHits),x+52,y+40,.65f,new Color(.1f,.22f,.36f,1));shapes.begin(ShapeRenderer.ShapeType.Filled);}
        }
        panel(22,215,436,88);
        for(int i=0;i<TileBoard.TRAY_CAPACITY;i++){float x=34+i*59;rect(x,230,51,54,new Color(.1f,.14f,.23f,1));
            if(i<board.tray.size()){int k=board.tray.get(i);rect(x+3,233,45,48,COLORS[k]);shapes.end();center(String.valueOf((char)('A'+k)),x+25,250,1,Color.WHITE);shapes.begin(ShapeRenderer.ShapeType.Filled);}}
        button("SHUFFLE  "+save.shuffleCount,25,112,205,62,new Color(.29f,.43f,.66f,1));
        button("UNDO  "+save.undoCount,250,112,205,62,new Color(.57f,.39f,.68f,1));shapes.end();
        center("LEFT  "+board.remainingTiles()+"     COINS  "+save.coins,240,315,.9f,GOLD);
        center("Tap a tile • Match 3 • Don't fill the tray",240,75,.76f,Color.WHITE);
    }

    private void result(){
        shapes.begin(ShapeRenderer.ShapeType.Filled);rect(0,0,W,H,BG);panel(35,300,410,270);
        button(victory?"CONTINUE":"RETRY",75,350,330,66,new Color(.19f,.62f,.46f,1));
        button("LEVELS",130,245,220,54,new Color(.30f,.37f,.52f,1));shapes.end();
        center(victory?"LEVEL COMPLETE!":"TRY AGAIN",240,510,1.7f,victory?GOLD:new Color(1,.48f,.48f,1));
        center(resultText,240,445,1,Color.WHITE);center("COINS  "+save.coins,240,175,1,GOLD);
    }

    private void shop(){
        top("ROYAL SHOP");center("Spend coins on useful items",240,750,.95f,Color.WHITE);
        shapes.begin(ShapeRenderer.ShapeType.Filled);panel(35,570,410,115);panel(35,420,410,115);panel(35,270,410,115);
        button("BUY  +1 LIFE  •  150",65,600,350,58,new Color(.20f,.60f,.46f,1));
        button("BUY  SHUFFLE  •  100",65,450,350,58,new Color(.29f,.43f,.66f,1));
        button("BUY  UNDO  •  80",65,300,350,58,new Color(.57f,.39f,.68f,1));
        button("BACK",140,100,200,58,new Color(.30f,.37f,.52f,1));shapes.end();
        center("YOUR COINS: "+save.coins,240,710,1,GOLD);
    }

    private void startLevel(int selected){
        level=selected;save.restoreLives();
        if(save.lives<=0){victory=false;resultText="No lives left. Visit the shop.";screen=Screen.RESULT;return;}
        if(!save.useLife())return;board=new TileBoard(level);screen=Screen.PLAY;
    }
    private void finish(boolean won){
        victory=won;if(won){int reward=50+level*5;save.completeLevel(level,reward);resultText="You earned "+reward+" coins!";}
        else resultText="The tray is full. Try a new strategy.";screen=Screen.RESULT;
    }

    private void touch(float x,float y){
        switch(screen){
            case HOME:
                if(y>330&&y<440)screen=Screen.MODES;
                else if(y>220&&y<315)screen=Screen.SHOP;
                break;
            case MODES:
                if(y>520&&y<620)screen=Screen.LEVELS;else if(y<145)screen=Screen.HOME;
                break;
            case LEVELS:
                if(y<125){screen=Screen.HOME;break;}
                if(y>180&&y<710){int col=(int)((x-38)/103),row=(int)((625-y)/105);if(col>=0&&col<4&&row>=0&&row<5){int n=row*4+col+1;if(n<=20&&n<=save.unlockedLevel)startLevel(n);}}
                break;
            case PLAY:
                if(y>=345&&y<=715&&x>=25&&x<=455){int col=(int)((x-31)/70),row=(int)((646-y)/59);if(col>=0&&col<6&&row>=0&&row<6){board.select(row*6+col);if(board.won)finish(true);else if(board.lost)finish(false);}}
                else if(y>=105&&y<=185){if(x<240)shuffle();else undo();}
                break;
            case RESULT:
                if(y>330&&y<440){if(victory)screen=Screen.LEVELS;else startLevel(level);}else if(y>220&&y<310)screen=Screen.LEVELS;
                break;
            case SHOP:
                if(y>570&&y<675){if(save.lives<5&&save.spendCoins(150))save.addLife();}
                else if(y>420&&y<535){if(save.spendCoins(100)){save.shuffleCount++;save.save();}}
                else if(y>270&&y<385){if(save.spendCoins(80)){save.undoCount++;save.save();}}
                else if(y<165)screen=Screen.HOME;
                break;
        }
    }
    private void shuffle(){
        if(save.shuffleCount>0)save.shuffleCount--;else if(!save.spendCoins(100))return;
        board.shuffleRemaining(++shuffleSeed);save.save();
    }
    private void undo(){
        if(board.tray.isEmpty())return;
        if(save.undoCount>0)save.undoCount--;else if(!save.spendCoins(80))return;
        board.undoLast();save.save();
    }
    @Override public void resize(int width,int height){viewport.update(width,height,true);camera.position.set(W/2,H/2,0);camera.update();}
    @Override public void dispose(){if(save!=null)save.save();if(shapes!=null)shapes.dispose();if(batch!=null)batch.dispose();if(font!=null)font.dispose();}
}