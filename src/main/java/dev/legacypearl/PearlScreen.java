package dev.legacypearl;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import java.awt.Color;
import java.util.Locale;

final class PearlScreen extends Screen {
    private static final int W=390,H=244;
    private static final int GOLD=0xffe1bd76, WHITE=0xffececf2, MUTED=0xff9699a8;
    private static final int PANEL=0xff111218, CARD=0xff1a1c24, TRACK=0xff343743;
    private int left, top, selected=0, dragging=-1;
    private float hue,sat,brightness;
    private boolean syncing;
    private TextFieldWidget hex;
    private static final String[] NAMES={"In flight","Landed","Circle"};
    private static final int R=28, WX=238,WY=173,BX=278,BY=145,BH=56;
    private final int[][] wheel=new int[2*R+1][2*R+1];

    PearlScreen(){super(Text.literal("Legacy Pearl Engine"));
        for(int y=-R;y<=R;y+=2) for(int x=-R;x<=R;x+=2){
            double d=Math.hypot(x,y); if(d>R)continue;
            float h=(float)((Math.atan2(y,x)/(2*Math.PI)+1)%1);
            wheel[y+R][x+R]=Color.HSBtoRGB(h,(float)(d/R),1f);
        }
    }
    @Override protected void init(){
        left=(width-W)/2;top=(height-H)/2;dragging=-1;
        hex=new TextFieldWidget(textRenderer,left+301,top+169,65,15,Text.literal(net.minecraft.client.resource.language.I18n.translate("legacy_pearl_engine.ui.1e56f1fe")));
        hex.setMaxLength(7);
        hex.setChangedListener(s->{if(!syncing && s.matches("#?[0-9a-fA-F]{6}")){
            setColor(Integer.parseInt(s.replace("#",""),16));loadHsb();
        }});
        addDrawableChild(hex);loadHsb();syncHex();
    }
    private PearlConfig cfg(){return PearlClient.config;}
    private int color(){return switch(selected){case 0->cfg().active;case 1->cfg().landed;default->cfg().ring;};}
    private void setColor(int c){c&=0xffffff;switch(selected){case 0->cfg().active=c;case 1->cfg().landed=c;default->cfg().ring=c;}}
    private void loadHsb(){int c=color();float[] h=Color.RGBtoHSB(c>>16&255,c>>8&255,c&255,null);hue=h[0];sat=h[1];brightness=h[2];}
    private void syncHex(){syncing=true;hex.setText(String.format(Locale.ROOT,"#%06X",color()));syncing=false;}
    private void applyHsb(){setColor(Color.HSBtoRGB(hue,sat,brightness));syncHex();}
    private int rgb(int c){return 0xff000000|c;}
    private void fill(DrawContext c,int x,int y,int w,int h,int col){if(w>0&&h>0)c.fill(left+x,top+y,left+x+w,top+y+h,col);}
    private void rounded(DrawContext c,int x,int y,int w,int h,int col){
        fill(c,x+2,y,w-4,h,col);fill(c,x,y+2,2,h-4,col);fill(c,x+w-2,y+2,2,h-4,col);
        fill(c,x+1,y+1,1,1,col);fill(c,x+w-2,y+1,1,1,col);fill(c,x+1,y+h-2,1,1,col);fill(c,x+w-2,y+h-2,1,1,col);
    }
    private void text(DrawContext c,String s,int x,int y,int col){c.drawTextWithShadow(textRenderer,s,left+x,top+y,col);}
    private void centered(DrawContext c,String s,int x,int y,int col){c.drawCenteredTextWithShadow(textRenderer,s,left+x,top+y,col);}
    private boolean hit(double x,double y,int bx,int by,int w,int h){return x>=bx&&x<bx+w&&y>=by&&y<by+h;}
    private void toggle(DrawContext c,String name,int y,boolean on){
        rounded(c,14,y,172,17,CARD);text(c,name,20,y+5,WHITE);
        rounded(c,155,y+3,25,11,on?GOLD:TRACK);rounded(c,on?169:157,y+4,9,9,on?0xff292319:WHITE);
    }
    private void slider(DrawContext c,String name,String val,int y,double fraction){
        text(c,name,20,y,WHITE);text(c,val,180-textRenderer.getWidth(val),y,MUTED);
        rounded(c,20,y+13,160,4,TRACK);int n=(int)Math.round(160*fraction);
        fill(c,21,y+14,Math.max(0,n-1),2,GOLD);rounded(c,17+n,y+11,6,8,WHITE);
    }
    @Override public void render(DrawContext c,int mouseX,int mouseY,float delta){
        c.fill(0,0,width,height,0xd907080c);
        rounded(c,0,0,W,H,PANEL);fill(c,3,0,W-6,1,GOLD);
        text(c,"LEGACY PEARL ENGINE",14,10,GOLD);text(c,net.minecraft.client.resource.language.I18n.translate("legacy_pearl_engine.ui.8428ac23"),328,10,MUTED);
        fill(c,14,25,W-28,1,TRACK);
        PearlConfig p=cfg();
        text(c,net.minecraft.client.resource.language.I18n.translate("legacy_pearl_engine.ui.eb2c6318"),14,32,MUTED);
        toggle(c,net.minecraft.client.resource.language.I18n.translate("legacy_pearl_engine.ui.3482321"),44,p.enabled);toggle(c,net.minecraft.client.resource.language.I18n.translate("legacy_pearl_engine.ui.63080b33"),63,p.circle);toggle(c,net.minecraft.client.resource.language.I18n.translate("legacy_pearl_engine.ui.87d064d6"),82,p.includeUnknown);
        slider(c,net.minecraft.client.resource.language.I18n.translate("legacy_pearl_engine.ui.47f13dc2"),p.radius+" px",108,(p.radius-12)/52.0);
        slider(c,net.minecraft.client.resource.language.I18n.translate("legacy_pearl_engine.ui.c4255d8"),p.arrowSize+" px",134,(p.arrowSize-3)/9.0);
        slider(c,net.minecraft.client.resource.language.I18n.translate("legacy_pearl_engine.ui.bb356349"),Integer.toString(p.maxPearls),160,(p.maxPearls-1)/2.0);
        slider(c,net.minecraft.client.resource.language.I18n.translate("legacy_pearl_engine.ui.9daeb548"),String.format(Locale.ROOT,"%.1f s",p.seconds),186,(p.seconds-.5)/4.5);
        fill(c,196,32,1,176,TRACK);
        rounded(c,205,32,171,77,CARD);text(c,net.minecraft.client.resource.language.I18n.translate("legacy_pearl_engine.ui.d90c0874"),211,37,MUTED);
        int px=left+291,py=top+76, r=(int)Math.round(12+15*(p.radius-12)/52.0);
        c.fill(px-4,py,px+5,py+1,WHITE);c.fill(px,py-4,px+1,py+5,WHITE);
        if(p.enabled){
            if(p.circle)PearlClient.drawRing(c,px,py,r,0x99000000|p.ring);
            int s=Math.max(3,(int)Math.round(p.arrowSize*.65));
            PearlClient.arrow(c,px,py,r,s,0.7,rgb(p.active));
            if(p.maxPearls>=2)PearlClient.arrow(c,px,py,r,s,2,rgb(p.active));
            if(p.maxPearls>=3)PearlClient.arrow(c,px,py,r,s,4.1,rgb(p.landed));
        }
        for(int i=0;i<3;i++){
            int x=205+i*57;int col=i==0?p.active:i==1?p.landed:p.ring;
            rounded(c,x,116,55,18,i==selected?0xff454039:CARD);
            rounded(c,x+4,121,7,8,rgb(col));text(c,Lang.tr(NAMES[i]),x+14,121,i==selected?GOLD:WHITE);
        }
        for(int y=-R;y<=R;y+=2)for(int x=-R;x<=R;x+=2){int col=wheel[y+R][x+R];if(col!=0)fill(c,WX+x,WY+y,2,2,col);}
        int sx=WX+(int)Math.round(Math.cos(hue*Math.PI*2)*sat*R),sy=WY+(int)Math.round(Math.sin(hue*Math.PI*2)*sat*R);
        PearlClient.drawRing(c,left+sx,top+sy,3,0xff111118);PearlClient.drawRing(c,left+sx,top+sy,4,WHITE);
        for(int y=0;y<BH;y++)fill(c,BX,BY+y,10,1,Color.HSBtoRGB(hue,sat,1-y/(float)(BH-1)));
        int vy=BY+Math.round((1-brightness)*(BH-1));fill(c,BX-2,vy,14,1,WHITE);
        rounded(c,301,145,65,16,rgb(color()));text(c,"HEX",301,160,MUTED);
        text(c,net.minecraft.client.resource.language.I18n.translate("legacy_pearl_engine.ui.9d740871"),270,202,MUTED);
        fill(c,14,214,W-28,1,TRACK);
        rounded(c,14,221,78,17,hit(mouseX-left,mouseY-top,14,221,78,17)?TRACK:CARD);centered(c,net.minecraft.client.resource.language.I18n.translate("legacy_pearl_engine.ui.4b32d2f"),53,226,WHITE);
        rounded(c,298,221,78,17,hit(mouseX-left,mouseY-top,298,221,78,17)?0xfff2d598:GOLD);centered(c,net.minecraft.client.resource.language.I18n.translate("legacy_pearl_engine.ui.2097a2"),337,226,0xff211b13);
        super.render(c,mouseX,mouseY,delta);
    }
    private void updateDrag(double x,double y){
        PearlConfig p=cfg();double f=Math.clamp((x-20)/160.0,0,1);
        switch(dragging){
            case 0->p.radius=12+(int)Math.round(f*52);
            case 1->p.arrowSize=3+(int)Math.round(f*9);
            case 2->p.maxPearls=1+(int)Math.round(f*2);
            case 3->p.seconds=.5+Math.round(f*9)*.5;
            case 4->{double dx=x-WX,dy=y-WY;float s=(float)Math.clamp(Math.hypot(dx,dy)/R,0,1);if(s>.001)hue=(float)((Math.atan2(dy,dx)/(2*Math.PI)+1)%1);sat=s;applyHsb();}
            case 5->{brightness=(float)Math.clamp(1-(y-BY)/(BH-1),0,1);applyHsb();}
        }
    }
    @Override public boolean mouseClicked(Click click,boolean doubled){
        if(click.button()!=0)return super.mouseClicked(click,doubled);
        double x=click.x()-left,y=click.y()-top;PearlConfig p=cfg();
        if(hit(x,y,301,169,65,15))return super.mouseClicked(click,doubled);
        hex.setFocused(false);
        if(hit(x,y,14,44,172,17)){p.enabled=!p.enabled;return true;}
        if(hit(x,y,14,63,172,17)){p.circle=!p.circle;return true;}
        if(hit(x,y,14,82,172,17)){p.includeUnknown=!p.includeUnknown;return true;}
        for(int i=0;i<4;i++)if(hit(x,y,14,108+i*26,172,23)){dragging=i;updateDrag(x,y);return true;}
        for(int i=0;i<3;i++)if(hit(x,y,205+i*57,116,55,18)){selected=i;loadHsb();syncHex();return true;}
        if(Math.hypot(x-WX,y-WY)<=R+2){dragging=4;updateDrag(x,y);return true;}
        if(hit(x,y,BX-3,BY-2,16,BH+4)){dragging=5;updateDrag(x,y);return true;}
        if(hit(x,y,14,221,78,17)){PearlClient.config=new PearlConfig();loadHsb();syncHex();return true;}
        if(hit(x,y,298,221,78,17)){close();return true;}
        return super.mouseClicked(click,doubled);
    }
    @Override public boolean mouseDragged(Click click,double dx,double dy){if(dragging>=0){updateDrag(click.x()-left,click.y()-top);return true;}return super.mouseDragged(click,dx,dy);}
    @Override public boolean mouseReleased(Click click){if(dragging>=0){dragging=-1;return true;}return super.mouseReleased(click);}
    @Override public boolean shouldPause(){return false;}
    @Override public void close(){PearlClient.config.save();if(client!=null)client.setScreen(null);}
}
