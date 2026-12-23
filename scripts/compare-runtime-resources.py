#!/usr/bin/env python3
"""Compare pre/post isolation compilers locally. Outputs counts, not protected asset bytes."""
import argparse
from collections import Counter
from io import BytesIO
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import zipfile

package='com.shipovskijkorp.ic2modernadapter'
packagepath=Path(*package.split('.'))
names='OriginalContentManifest ContentIds VanillaBasalt OriginalItemModels OriginalTranslationKeys EuCableVariant EuUtil EuElectricItemSpec ExplosiveKind SilverOreVariant Ic2FluidSpec UpgradeKind MachineSpec LegacyMachineRecipeCompiler LegacyMachineRecipeParser LegacyMachineRecipeDefinition LegacyMachineRecipeRegistry LegacyRecipeCompiler LegacyIniRecipeParser LegacyRecipeDefinition RecipeLoadTracker'.split()
stubs={
 'net.minecraft.world.level.block.state.BlockState':'public class BlockState {}',
 'net.minecraft.world.item.ItemStack':'public class ItemStack { public boolean isEmpty(){ throw new AssertionError("Unexpected game call"); } public int getCount(){ throw new AssertionError("Unexpected game call"); }}',
 package+'.energy.cable.CableBlock':'public class CableBlock {public static EuCableVariant variant(net.minecraft.world.level.block.state.BlockState s){throw new AssertionError("Unexpected game call");}}',
 package+'.content.block.MachineFacingBlock':'public class MachineFacingBlock {public static String path(net.minecraft.world.level.block.state.BlockState s){throw new AssertionError("Unexpected game call");}}',
 package+'.recipe.LegacyRecipeRuntime':'public class LegacyRecipeRuntime {public static boolean matchesIngredient(String s,net.minecraft.world.item.ItemStack i){throw new AssertionError("Unexpected game call");}}',
 'org.jetbrains.annotations.Nullable':'public @interface Nullable {}',
}


def compile_and_measure(repo, before, reference, gson, javac, java):
    with tempfile.TemporaryDirectory(prefix="ic2ma-runtime-comparison-") as temp:
        tmp = Path(temp)
        out = tmp / "classes"
        out.mkdir()
        game = tmp / "instance"
        (game / "ic2-original").mkdir(parents=True)
        shutil.copyfile(reference, game / "ic2-original/industrialcraft-2-2.8.222-ex112.jar")
        source = repo / "source-shared/src/main/java" / packagepath
        paths = sorted((source / "resource").glob("*.java"))
        required = names + (["CropKind"] if (source / "resource/CropVisuals.java").is_file() else [])
        for name in required:
            matches = list(source.rglob(name + ".java"))
            if len(matches) != 1:
                raise RuntimeError(f"Expected a single {name}.java, found {len(matches)}")
            paths.extend(matches)
        for name, declaration in stubs.items():
            path = tmp / Path(*name.split(".")).with_suffix(".java")
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text("package " + name.rsplit(".", 1)[0] + ";\n" + declaration, encoding="utf-8")
            paths.append(path)
        body='''package com.shipovskijkorp.ic2modernadapter.resource;
      import java.nio.file.*;import java.util.*;import java.security.*;import java.awt.image.BufferedImage;import java.io.*;import javax.imageio.ImageIO;
      import com.shipovskijkorp.ic2modernadapter.machine.*;
      public class CompareRuntimePack {
       static String hash(byte[] bytes) throws Exception {return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
       static byte[] bucket(int type) throws Exception {BufferedImage i=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);for(int y=2;y<14;y++)for(int x=3;x<13;x++)if(x==3||x==12||y==13||type!=0)i.setRGB(x,y,type==0?0xff888888:type==1?0xff2255aa:0xffff6622);var b=new ByteArrayOutputStream();ImageIO.write(i,"png",b);return b.toByteArray();}
       static void show(String group,String path,byte[] bytes) throws Exception {System.out.println(group+"\\t"+path+"\\t"+hash(bytes));}
       public static void main(String[] args) throws Exception {Path game=Path.of(args[0]);
       for (String type: List.of("forge","neoforge","fabric")) {
        var bucket=type.equals("forge")?FluidBucketModels.forge():type.equals("neoforge")?FluidBucketModels.neoForge():FluidBucketModels.vanilla(bucket(0),bucket(1),bucket(2));
       '''+('''  var p=IC2RuntimeResourceCompiler.compileFromGameDirectory(game,bucket);
        for(var e:new TreeMap<>(p.clientResources()).entrySet())show(type,e.getKey(),e.getValue());
        if(type.equals("forge"))for(var e:new TreeMap<>(p.serverDataResources()).entrySet())show("server",e.getKey(),e.getValue());
       ''' if before else '''  var p=IC2RuntimeResourceCompiler.compileClient(game,bucket);
        for(String key:new TreeSet<>(p.paths()))try(var in=p.open(key)){show(type,key,in.readAllBytes());}
        if(type.equals("forge"))for(boolean modern:new boolean[]{false,true}){var server=RuntimeRecipeImport.compile(game,modern);for(String key:new TreeSet<>(server.paths()))try(var in=server.open(key)){show("server",key,in.readAllBytes());}}
       ''')+'''
       }
       for(var spec:MachineSpec.values()){var rows=LegacyMachineRecipeRegistry.recipes(spec);for(int i=0;i<rows.size();i++)show("machines",spec.name()+"/"+i,rows.get(i).toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));}
       }
      }'''
        path = tmp / "CompareRuntimePack.java"
        path.write_text(body, encoding="utf-8")
        paths.append(path)
        subprocess.run([javac, "--release", "17", "-encoding", "UTF-8", "-cp", str(gson), "-d", str(out), *map(str, paths)], check=True)
        cp = os.pathsep.join(map(str, [out, gson, repo / "source-shared/src/main/resources"]))
        result = subprocess.run([java, "-Djava.awt.headless=true", "-cp", cp, package + ".resource.CompareRuntimePack", str(game)], check=True, stdout=subprocess.PIPE, text=True)
        records = {}
        for line in result.stdout.splitlines():
            group, path, digest = line.split("\t")
            if (group, path) in records:
                raise RuntimeError("Duplicate result: " + group + ":" + path)
            records[group, path] = digest
        return records


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--baseline", required=True, help="Git revision immediately before Stage 5")
    parser.add_argument("--reference", required=True, type=Path, help="Local, exact original IC2 JAR")
    parser.add_argument("--gson", required=True, type=Path, help="Local Gson library JAR; no download performed")
    args = parser.parse_args()
    root = Path(__file__).resolve().parents[1]
    reference = args.reference.resolve(strict=True)
    gson = args.gson.resolve(strict=True)
    suffix = ".exe" if os.name == "nt" else ""
    home = os.environ.get("JAVA_HOME")
    javac = str(Path(home) / "bin" / ("javac" + suffix)) if home else shutil.which("javac")
    java = str(Path(home) / "bin" / ("java" + suffix)) if home else shutil.which("java")
    if not javac or not java:
        parser.error("A local JDK 17+ is required")
    with tempfile.TemporaryDirectory(prefix="ic2ma-runtime-baseline-") as temp:
        baseline = Path(temp)
        revision = subprocess.check_output(["git", "rev-parse", "--verify", args.baseline + "^{commit}"], cwd=root, text=True).strip()
        raw = subprocess.check_output(["git", "archive", "--format=zip", revision], cwd=root)
        with zipfile.ZipFile(BytesIO(raw)) as archive:
            for entry in archive.infolist():
                destination = (baseline / entry.filename).resolve()
                if not destination.is_relative_to(baseline.resolve()):
                    raise RuntimeError("Unexpected baseline archive path")
                archive.extract(entry, baseline)
        print("Compiling baseline:", revision, flush=True)
        before = compile_and_measure(baseline, True, reference, gson, javac, java)
        print("Compiling current source", flush=True)
        after = compile_and_measure(root, False, reference, gson, javac, java)
    added = after.keys() - before.keys()
    removed = before.keys() - after.keys()
    changed = {key for key in before.keys() & after.keys() if before[key] != after[key]}
    expected = {(group, path) for group, path in before if group in {"forge", "neoforge", "fabric"} and path.startswith(("config/", "guidef/", "loot_tables/"))}
    print("Baseline:", dict(Counter(group for group, _ in before)))
    print("Current:", dict(Counter(group for group, _ in after)))
    print("Removed:", dict(Counter((group, path.split("/", 1)[0]) for group, path in removed)))
    print("Common:", len(before.keys() & after.keys()), "changed:", len(changed), "added:", len(added))
    # The later data-provenance pass moved the 12 pre-existing bundled chest tables into
    # the runtime server pack. Their semantic parity is checked by check-data-conversion.py.
    expected_added = set()
    if (root / "scripts/provenance/chest-loot-fingerprints.json").is_file():
        import json
        names = json.loads((root / "scripts/provenance/chest-loot-fingerprints.json").read_text(encoding="utf-8"))
        expected_added = {("server", name) for name in names} | {("server", name.replace("loot_tables/", "loot_table/")) for name in names}
        subprocess.run([__import__("sys").executable, str(root / "scripts/check-data-conversion.py"), "--reference", str(reference)], check=True)
    if added != expected_added or changed or removed != expected:
        raise SystemExit("FAIL: unexpected compiled output change")
    for group in ("forge", "neoforge", "fabric"):
        if sum(g == group for g, _ in removed) != 82:
            raise SystemExit("FAIL: unexpected removed entry count for " + group)
    if sum(g == "server" and p.startswith("recipes/") for g, p in after) != 460 or sum(g == "server" and p.startswith("recipe/") for g, p in after) != 460 or sum(g == "machines" for g, _ in after) != 217:
        raise SystemExit("FAIL: unexpected recipe inventory")
    print("PASS: retained client resources, both target recipe formats and machine records are identical")


if __name__ == "__main__":
    main()
