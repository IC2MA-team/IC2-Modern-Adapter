#!/usr/bin/env python3
from pathlib import Path
import argparse
import os
import shutil
import subprocess, re, tempfile

# Compare extracted IC2MA render methods using a recording graphics stub, not a GPU.
parser = argparse.ArgumentParser(description="Compare common IC2MA screen renderBg methods against a pre-refactor Git revision.")
parser.add_argument("--baseline", required=True, help="Git revision containing the previous IC2MA screen implementation")
args = parser.parse_args()
root = Path(__file__).resolve().parents[1]
java_home = os.environ.get("JAVA_HOME")
suffix = ".exe" if os.name == "nt" else ""
def java_command(name):
    return str(Path(java_home) / "bin" / (name + suffix)) if java_home else shutil.which(name)
javac, java = java_command("javac"), java_command("java")
if not javac or not java:
    raise SystemExit("A local JDK 17+ is required (set JAVA_HOME or PATH).")
package='com.shipovskijkorp.ic2modernadapter'
base=root/'source-shared/src/main/java'/Path(package.replace('.','/'))
files=sorted(f for f in root.glob('source-families/*/src/main/java/**/client/screen/*.java') if f.stem in ('MachineScreen','GeneratorScreen','ElectricFurnaceScreen','IronFurnaceScreen','InductionFurnaceScreen'))
methods=['renderBg','drawProgress','drawDefaultBackground','drawSlot','drawLargeSlot','drawEnergyBolt','drawProgressArrow','drawFuelGauge','drawEnergyGauge','ratio','clamp01','blit','drawFuel']
with tempfile.TemporaryDirectory() as td:
 p=Path(td); sources=[]
 def write(path,s):
  f=p/path;f.parent.mkdir(parents=True,exist_ok=True);f.write_text(s, encoding="utf-8");sources.append(f)
 write('net/minecraft/resources/ResourceLocation.java','''package net.minecraft.resources;
 public record ResourceLocation(String value) {public ResourceLocation(String a,String b){this(a+":"+b);}public static ResourceLocation tryParse(String s){return new ResourceLocation(s);} public static ResourceLocation fromNamespaceAndPath(String a,String b){return new ResourceLocation(a,b);} }''')
 write('net/minecraft/network/chat/Component.java','''package net.minecraft.network.chat; public record Component(String text){public static Component literal(String s){return new Component(s);}public static Component translatable(String s){return new Component(s);}}''')
 write('net/minecraft/client/gui/GuiGraphics.java','''package net.minecraft.client.gui;import java.util.*;import net.minecraft.resources.ResourceLocation;import net.minecraft.network.chat.Component;
 public class GuiGraphics {public final List<String> trace=new ArrayList<>();public void blit(ResourceLocation tex,int... values){trace.add(tex.value()+Arrays.toString(values));} public void drawString(Object font,Component c,int x,int y,int color,boolean shadow){trace.add("label:"+c.text()+":"+x+":"+y+":"+color+":"+shadow);} }''')
 pre=f'''package {package}.client.screen;
 import java.util.*;import net.minecraft.client.gui.GuiGraphics;import net.minecraft.resources.ResourceLocation;import net.minecraft.network.chat.Component;
 public class GuiDifferential {{
 record MachineSpec(MachineSpec.ProgressStyle progressStyle) {{enum ProgressStyle {{CRUSH, TRIANGLE, DROP, METAL_FORMER, ORE_WASHING, CENTRIFUGE, CANNING, RECYCLER}}}}
 static class Menu {{int energy,capacity,progress,maxProgress,fuel,totalFuel,heat; MachineSpec spec;
 Menu(Random r){{energy=r.nextInt(1500000)-1000;capacity=r.nextInt(1000000)-100;progress=r.nextInt(1000)-10;maxProgress=r.nextInt(500)-10;fuel=r.nextInt(1000)-10;totalFuel=r.nextInt(500)-10;heat=r.nextInt(130)-10;spec=new MachineSpec(MachineSpec.ProgressStyle.values()[r.nextInt(8)]);}}
 int getEuStored(){{return energy;}} int getEuCapacity(){{return capacity;}}int getProgress(){{return progress;}}int getMaxProgress(){{return maxProgress;}}int getFuel(){{return fuel;}}int getTotalFuel(){{return totalFuel;}}int getHeatPercent(){{return heat;}} MachineSpec getMachineSpec(){{return spec;}}
 }}
 static abstract class Fixture {{int leftPos,topPos,imageWidth=176,imageHeight=166;Object font;Menu menu; Fixture(long seed){{Random r=new Random(seed);leftPos=r.nextInt(1000)-200;topPos=r.nextInt(1000)-200;menu=new Menu(r);}} abstract void renderBg(GuiGraphics g,float t,int x,int y);}}
 '''
 def grab(s,name):
  m=re.search(r'(?:protected|private)(?: static)? (?:void|float) '+name+r'\([^)]*\)\s*\{',s)
  if not m:return ''
  i=m.end();d=1
  while d:
   d+=(s[i]=='{')-(s[i]=='}');i+=1
  return s[m.start():i]
 bodies=[];runs=[]
 for i,f in enumerate(files):
  old=subprocess.check_output(['git','-C',str(root),'show',args.baseline+':'+f.relative_to(root).as_posix()],encoding="utf-8")
  new=f.read_text(encoding="utf-8")
  for tag,s in [('Old',old),('New',new)]:
   constants='\n'.join(re.findall(r'private static final (?:int (?:ENERGY_X|ENERGY_Y)|ResourceLocation (?:COMMON|INPUT_OVERLAY|OUTPUT_OVERLAY))\s*=.*?;',s,re.S))
   bodies.append(f'static class {tag}{i} extends Fixture {{\n {tag}{i}(long seed){{super(seed);}}\n'+constants+'\n'+'\n'.join(grab(s,m) for m in methods)+'\n}')
  runs.append(f'run("{f.relative_to(root).parts[1]}:{f.stem}", Old{i}::new,New{i}::new);')
 post='''interface Factory {Fixture make(long seed);} static void run(String name,Factory a,Factory b){Random rng=new Random(26103);for(int i=0;i<1000;i++){long seed=rng.nextLong();GuiGraphics x=new GuiGraphics(),y=new GuiGraphics();a.make(seed).renderBg(x,0,0,0);b.make(seed).renderBg(y,0,0,0);if(!x.trace.equals(y.trace))throw new AssertionError(name+" at "+i+"\\n"+x.trace+"\\n"+y.trace);}System.out.println("PASS "+name+" (1,000 ordered graphics traces)");} public static void main(String[] args){'''+''.join(runs)+'''System.out.println("10,000 full renderBg method traces matched");}}'''
 write('GuiDifferential.java',pre+'\n'.join(bodies)+post)
 sources += [base/'menu/PlayerInventoryLayout.java',base/'client/screen/GuiAtlasGeometry.java',base/'client/screen/CommonGuiAtlas.java']
 out=p/'classes';out.mkdir();subprocess.run([javac,'--release','17','-encoding','UTF-8','-d',str(out),*map(str,sources)],check=True)
 subprocess.run([java,'-Xmx128m','-cp',str(out),package+'.client.screen.GuiDifferential'],check=True)
