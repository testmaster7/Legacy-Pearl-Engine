package dev.legacypearl;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import java.util.Locale;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;

final class PearlScreen extends Screen {
    private int left, top, panelW, controlsW, previewX;
    PearlScreen() { super(Text.literal("Legacy Pearl Engine")); }
    @Override protected void init() {
        panelW=Math.min(width-12,400); left=(width-panelW)/2; top=Math.max(4,(height-220)/2);
        controlsW=Math.min(180,panelW/2-10); previewX=left+controlsW+(panelW-controlsW)/2;
        PearlConfig c=PearlClient.config;
        int x=left+8, y=top+25;
        addDrawableChild(ButtonWidget.builder(toggle("Tracker",c.enabled), b->{c.enabled=!c.enabled;b.setMessage(toggle("Tracker",c.enabled));}).dimensions(x,y,controlsW,18).build());
        addDrawableChild(ButtonWidget.builder(toggle("Circle",c.circle), b->{c.circle=!c.circle;b.setMessage(toggle("Circle",c.circle));}).dimensions(x,y+20,controlsW,18).build());
        addDrawableChild(ButtonWidget.builder(toggle("Unknown owners",c.includeUnknown), b->{c.includeUnknown=!c.includeUnknown;b.setMessage(toggle("Unknown owners",c.includeUnknown));}).dimensions(x,y+40,controlsW,18).build());
        slider(x,y+62,"Radius",12,64,c.radius,1,v->c.radius=(int)v);
        slider(x,y+82,"Arrow size",3,12,c.arrowSize,1,v->c.arrowSize=(int)v);
        slider(x,y+102,"Max pearls",1,3,c.maxPearls,1,v->c.maxPearls=(int)v);
        slider(x,y+122,"Hold (s)",0.5,5,c.seconds,0.5,v->c.seconds=v);
        int colorX=left+controlsW+16, fieldWidth=Math.max(40,panelW-controlsW-24);
        colorField(colorX,top+132,fieldWidth,c.active,v->c.active=v);
        colorField(colorX,top+155,fieldWidth,c.landed,v->c.landed=v);
        colorField(colorX,top+178,fieldWidth,c.ring,v->c.ring=v);
        int bottom=top+200;
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset"),b->{PearlClient.config=new PearlConfig(); clearChildren(); init();}).dimensions(x,bottom,controlsW/2-2,18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"),b->close()).dimensions(x+controlsW/2+2,bottom,controlsW/2-2,18).build());
    }
    private static Text toggle(String label,boolean value) {return Text.literal(label+": "+(value?"ON":"OFF"));}
    private void slider(int x,int y,String label,double min,double max,double initial,double step,DoubleConsumer setter) {
        addDrawableChild(new SliderWidget(x,y,controlsW,18,Text.literal(format(label,initial,step)),(initial-min)/(max-min)) {
            private double actual(){return Math.clamp(min+Math.round(value*(max-min)/step)*step,min,max);}
            @Override protected void updateMessage(){setMessage(Text.literal(format(label,actual(),step)));}
            @Override protected void applyValue(){setter.accept(actual());}
        });
    }
    private static String format(String label,double v,double step){return label+": "+String.format(Locale.ROOT,step<1?"%.1f":"%.0f",v);}
    private void colorField(int x,int y,int w,int initial,IntConsumer setter){
        TextFieldWidget f=new TextFieldWidget(textRenderer,x,y,w,13,Text.literal("Hex color"));
        f.setMaxLength(7); f.setText(String.format(Locale.ROOT,"#%06X",initial));
        f.setChangedListener(s->{if(s.matches("#?[0-9a-fA-F]{6}")) setter.accept(Integer.parseInt(s.replace("#",""),16));});
        addDrawableChild(f);
    }
    @Override public void render(DrawContext ctx,int mouseX,int mouseY,float delta){
        ctx.fill(0,0,width,height,0xdd08090d);
        ctx.fill(left,top,left+panelW,top+220,0xff15161d);
        ctx.fill(left,top,left+panelW,top+2,0xffc9a65a);
        ctx.drawCenteredTextWithShadow(textRenderer,"LEGACY PEARL ENGINE",width/2,top+9,0xffe9c477);
        PearlConfig c=PearlClient.config;
        int py=top+75, r=Math.min(c.radius,Math.min(42,(panelW-controlsW)/2-12));
        r=Math.max(8,r);
        ctx.fill(previewX-4,py,previewX+5,py+1,0xffeeeeee);ctx.fill(previewX,py-4,previewX+1,py+5,0xffeeeeee);
        if(c.enabled){
            if(c.circle) PearlClient.drawRing(ctx,previewX,py,r,0x99000000|c.ring);
            PearlClient.arrow(ctx,previewX,py,r,c.arrowSize,0.7,0xff000000|c.active);
            if(c.maxPearls>=2) PearlClient.arrow(ctx,previewX,py,r,c.arrowSize,2.0,0xff000000|c.active);
            if(c.maxPearls>=3) PearlClient.arrow(ctx,previewX,py,r,c.arrowSize,4.1,0xff000000|c.landed);
        }
        int cx=left+controlsW+16;
        ctx.drawTextWithShadow(textRenderer,"Active color",cx,top+122,0xffdddddd);
        ctx.drawTextWithShadow(textRenderer,"Landed color (estimated)",cx,top+145,0xffdddddd);
        ctx.drawTextWithShadow(textRenderer,"Ring color",cx,top+168,0xffdddddd);
        super.render(ctx,mouseX,mouseY,delta);
    }
    @Override public boolean shouldPause(){return false;}
    @Override public void close(){PearlClient.config.save();if(client!=null)client.setScreen(null);}
}
