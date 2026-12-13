#!/usr/bin/env python3
from pathlib import Path
import argparse
import os
import shutil
import subprocess, re, tempfile

# This deliberately compares only IC2MA's own previous implementation. It does not
# inspect or include any IndustrialCraft Java code, nor simulate the Minecraft engine.
parser = argparse.ArgumentParser(description="Compare current quick-move methods with a pre-refactor IC2MA Git revision using synthetic slots.")
parser.add_argument("--baseline", required=True, help="Git revision containing the previous IC2MA menu implementation")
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
files=sorted(f for f in list(root.glob('source-shared/src/main/java/**/*Menu.java'))+list(root.glob('source-families/*/src/main/java/**/*Menu.java')) if 'MenuTransfer.execute' in f.read_text(encoding="utf-8"))

def method(s, name):
 m=re.search(r'public ItemStack quickMoveStack\([^)]*\)\s*\{',s);assert m, "Expected the existing IC2MA quickMoveStack declaration"
 i=m.end();d=1
 while d:
  d+=(s[i]=='{')-(s[i]=='}');i+=1
 return s[m.start():i].replace('quickMoveStack',name,1).replace(package+'.energy.storage.EuStorageItemHooks','EuStorageItemHooks')

# Values read from actual menu/block-entity declarations in the IC2MA baseline.
counts={'MachineMenu':7,'CannerMenu':8,'SolidCannerMenu':8,'ElectricFurnaceMenu':7,'EuStorageMenu':2,'GeneratorMenu':2,'IronFurnaceMenu':3,'InductionFurnaceMenu':7,'MetalFormerMenu':7,'OreWashingPlantMenu':11,'ThermalCentrifugeMenu':9,'ToolBoxMenu':9,'ContainmentBoxMenu':12,'BottlerMenu':8,'NukeMenu':9,'MagnetizerMenu':6,'ReactorMenu':58,'ReactorPortMenu':1,'OreScannerMenu':10,'PowerUnitMenu':-1,'StorageMenu':-1}
with tempfile.TemporaryDirectory(prefix='ic2ma-menu-diff-') as td:
 p=Path(td)
 def write(path,s):
  f=p/path; f.parent.mkdir(parents=True,exist_ok=True);f.write_text(s, encoding="utf-8");return f
 sources=[]
 sources.append(write('net/minecraft/world/entity/player/Player.java','package net.minecraft.world.entity.player; public class Player {}'))
 sources.append(write('net/minecraft/world/item/ItemStack.java','''package net.minecraft.world.item;
public final class ItemStack {
 public static final ItemStack EMPTY=new ItemStack(0,0);
 public final int kind; private int count;
 public ItemStack(int kind,int count){this.kind=kind;this.count=count;}
 public int getCount(){return count;}
 public boolean isEmpty(){return count<=0;}
 public ItemStack copy(){return new ItemStack(kind,count);}
 public void shrink(int n){count-=n;} public void grow(int n){count+=n;}
 public String toString(){return kind+":"+count;}
}'''))
 sources.append(write('net/minecraft/world/inventory/Slot.java','''package net.minecraft.world.inventory;
import java.util.List; import net.minecraft.world.item.ItemStack; import net.minecraft.world.entity.player.Player;
public class Slot {
 public final int id, capacity, flags; public ItemStack stack; public final List<String> trace;
 public Slot(int id, int capacity,int flags,ItemStack stack,List<String> trace){this.id=id;this.capacity=capacity;this.flags=flags;this.stack=stack;this.trace=trace;}
 public boolean hasItem(){trace.add("has:"+id);return !stack.isEmpty();}
 public ItemStack getItem(){trace.add("get:"+id);return stack;}
 public boolean mayPlace(ItemStack s){trace.add("place:"+id+":"+s);return (s.kind+id+flags)%3!=0;}
 public boolean mayPickup(Player p){trace.add("pickup:"+id);return (flags&1)!=0;}
 public boolean isActive(){trace.add("active:"+id);return (flags&2)!=0;}
 public void set(ItemStack s){trace.add("set:"+id+":"+s);stack=s;}
 public void setChanged(){trace.add("changed:"+id);}
 public void onTake(Player p,ItemStack s){trace.add("take:"+id+":"+s);}
}'''))
 pre='''import java.util.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.entity.player.Player;
import com.shipovskijkorp.ic2modernadapter.menu.*;
public class MenuDifferential {
 static List<String> trace;
 static boolean test(String name,int seed,ItemStack s){trace.add(name+":"+s);return (s.kind+seed)%3!=0;}
 static class AbstractElectricMachineBlockEntity {static final int SLOT_INPUT=0,SLOT_OUTPUT=1,SLOT_DISCHARGE=2,SLOT_UPGRADE_0=3,UPGRADE_SLOTS=4,SLOT_COUNT=7;static boolean isUpgradeStack(ItemStack s){return test("upgrade",1,s);}}
 static class AbstractElectricFurnaceBlockEntity {static final int SLOT_INPUT=0,SLOT_DISCHARGE=2,SLOT_COUNT=7;}
 static class AbstractIronFurnaceBlockEntity {static final int SLOT_INPUT=0,SLOT_FUEL=1,SLOT_COUNT=3;}
 static class AbstractInductionFurnaceBlockEntity {static final int SLOT_INPUT_A=0,SLOT_INPUT_B=1,SLOT_DISCHARGE=4,SLOT_COUNT=7;}
 static class AbstractCannerBlockEntity {static final int SLOT_CAN_INPUT=7;}
 static class AbstractSolidCannerBlockEntity {static final int SLOT_CAN_INPUT=7;}
 static class AbstractOreWashingPlantBlockEntity {static final int SLOT_FLUID=7;}
 static class AbstractEuStorageBlockEntity {static final int SLOT_CHARGE=0,SLOT_DISCHARGE=1,SLOT_COUNT=2;}
 static class GeneratorBlockEntityBase {static final int SLOT_CHARGE=0,SLOT_FUEL=1,SLOT_COUNT=2;static boolean isChargeItem(ItemStack s){return test("charge",1,s);}}
 static class GeneratorFuelHooks {static boolean isFuel(ItemStack s){return test("fuel",2,s);}}
 static class EuStorageItemHooks {static boolean canDischarge(ItemStack s,int max){return test("discharge",3,s);}}
 static class AbstractMagnetizerBlockEntity {static final int DISCHARGE=0,UPGRADE_START=1,SLOT_COUNT=5;}
 static class MagnetizerRules {static boolean acceptsUpgrade(int s){trace.add("magnetizerUpgrade:"+s);return s%3==0;}}
 static class ContentIdentity {static int itemPath(ItemStack s){trace.add("identity:"+s);return s.kind;}}
 static class ToolBoxItem {static boolean isAllowed(ItemStack s){return test("toolbox",2,s);}}
 static class ContainmentBoxItem {static boolean isAllowed(ItemStack s){return test("containment",1,s);}}
 static class NukeBlockEntityBase {static final int CORE=0,SHELL=1;static boolean accepts(int n,ItemStack s){return test("physical:"+n,n,s);}}
 enum MachineSpec { MACERATOR, RECYCLER }
 static class Container {boolean canPlaceItem(int slot, ItemStack s){return test("container:"+slot,slot,s);}}
 static class Spec {int slots; Spec(int n){slots=n;}}
 static abstract class Fixture {
  static final int SLOT_UPGRADE_0=3,UPGRADE_SLOTS=4,SLOT_DRAIN=0,SLOT_FILL=7,SLOT_DISCHARGE=2,COUNT=8,SIZE=58,RESULTS=10,TOOLBOX_SLOTS=9,BOX_SLOTS=12,BOOTS_SLOT=5,PLAYER_START=6,HOTBAR_START=33;
  int machineSlots; Spec spec; Container container=new Container(); List<Slot> slots=new ArrayList<>();
  List<String> events=new ArrayList<>(); ItemStack boxStack; boolean valid,noop; MachineSpec machineSpec;
  Fixture(int n,long seed,String name){
   Random r=new Random(seed); if(n<0) n=new int[]{0,1,4,9,27,45,63,126}[r.nextInt(8)];
   machineSlots=n;spec=new Spec(n);valid=r.nextInt(6)!=0;noop=r.nextInt(9)==0;machineSpec=r.nextBoolean()?MachineSpec.MACERATOR:MachineSpec.RECYCLER;
   for(int i=0;i<n+36;i++){
    if(name.equals("NukeMenu") && i>=2 && i<9){slots.add(slots.get(1));continue;}
    int capacity=r.nextInt(65),cnt=r.nextInt(4)==0?0:r.nextInt(65),kind=r.nextInt(9)+1;
    slots.add(new Slot(i,capacity,r.nextInt(8),new ItemStack(kind,cnt),events));
   }
   boxStack=slots.get(r.nextInt(slots.size())).stack;
  }
  boolean stillValid(Player p){trace.add("valid");return valid;}
  MachineSpec getMachineSpec(){trace.add("spec");return machineSpec;}
  boolean moveItemStackTo(ItemStack stack,int a,int b,boolean reverse){
   trace.add("range:"+a+":"+b+":"+reverse+":"+stack);
   if(a<0 || b>slots.size() || a>b)throw new AssertionError("invalid target range: "+a+":"+b+" of "+slots.size());
   boolean moved=false;
   for(int j=0;j<b-a && !stack.isEmpty();j++){
    Slot s=slots.get(reverse?b-1-j:a+j);
    if(s.stack==stack || !s.isActive() || !s.mayPlace(stack))continue;
    if(!s.stack.isEmpty() && s.stack.kind!=stack.kind) continue;
    int n=Math.min(stack.getCount(),Math.max(0,s.capacity-s.stack.getCount()));
    if(n>0){if(s.stack.isEmpty())s.stack=new ItemStack(stack.kind,n);else s.stack.grow(n);stack.shrink(n);moved=true;}
   }
   return moved || noop;
  }
  String state(){StringBuilder b=new StringBuilder();for(Slot s:slots)b.append(s.stack).append(';');return b.toString();}
  abstract ItemStack oldMove(Player p,int index); abstract ItemStack newMove(Player p,int index);
 }
'''
 body=[]; runs=[]
 for i,f in enumerate(files):
  name=f.stem;n=counts[name]
  old=subprocess.check_output(['git','-C',str(root),'show',args.baseline+':'+f.relative_to(root).as_posix()],encoding="utf-8")
  new=f.read_text(encoding="utf-8")
  body.append(f'''static class Case{i} extends Fixture {{
    static final int SLOT_COUNT={n if n>=0 else 0}, MACHINE_SLOTS={5 if name=='MagnetizerMenu' else n if n>=0 else 0};
    Case{i}(long seed){{super({n},seed,"{name}");}}
    {method(old,'oldMove')}
    {method(new,'newMove')}
  }}''')
  runs.append(f'run("{f.relative_to(root).parts[0]}:{f.relative_to(root).parts[1]}:{name}", Case{i}::new, {str(name=="GeneratorMenu").lower()});')
 post='''
 interface Factory { Fixture make(long seed); }
 static int scenarios;
 static void run(String name,Factory make,boolean generator) {
  Random rng=new Random(167821);
  for(int i=0;i<2000;i++){
   long seed=rng.nextLong();Fixture a=make.make(seed),b=make.make(seed);int index=rng.nextInt(a.slots.size()+4)-2;
   Player p=new Player();
   if(generator&&(index<0||index>=a.slots.size())){
    trace=b.events;if(!b.newMove(p,index).isEmpty()||!b.events.isEmpty())throw new AssertionError("invalid generator index accepted");
    continue;
   }
   trace=a.events;ItemStack ra=a.oldMove(p,index);trace=b.events;ItemStack rb=b.newMove(p,index);
   if(!ra.toString().equals(rb.toString())||!a.state().equals(b.state())||!a.events.equals(b.events))
    throw new AssertionError(name+" scenario "+i+" index="+index+" result "+ra+" / "+rb+"\\nold="+a.events+"\\nnew="+b.events);
   scenarios++;
  }
  System.out.println("PASS " + name);
 }
 public static void main(String[] args) {
 '''+'\n'.join(runs)+'''\n System.out.println("Matched actual menu methods: "+scenarios+" scenarios (invalid generator indices tested separately)");
 }
}'''
 sources.append(write('MenuDifferential.java',pre+'\n'.join(body)+post))
 sources += [base/'menu'/f'{n}.java' for n in ('MenuTransfer','TransferRoutes','PlayerInventoryLayout')]
 out=p/'classes';out.mkdir()
 subprocess.run([javac,'--release','17','-encoding','UTF-8','-d',str(out),*map(str,sources)],check=True)
 subprocess.run([java,'-Xmx256m','-cp',str(out),'MenuDifferential'],check=True)
