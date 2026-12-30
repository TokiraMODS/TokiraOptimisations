#!/usr/bin/env python3
"""Emit bounded GitHub Actions annotations for Paperweight bytecode inspection."""

from __future__ import annotations

import re
import subprocess
import sys
from pathlib import Path

CLASSES = [
    "net.minecraft.world.level.block.state.StateHolder",
    "net.minecraft.world.level.block.state.StateDefinition",
    "net.minecraft.world.level.block.state.BlockBehaviour$BlockStateBase$Cache",
    "net.minecraft.core.component.PatchedDataComponentMap",
    "net.minecraft.world.phys.shapes.VoxelShape",
    "net.minecraft.world.phys.shapes.ArrayVoxelShape",
    "net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape",
    "net.minecraft.world.phys.shapes.DiscreteVoxelShape",
    "net.minecraft.world.phys.shapes.SliceShape",
    "net.minecraft.world.phys.shapes.SubShape",
]


def javap(jar: str, class_name: str, *options: str) -> str:
    result = subprocess.run(
        ["javap", "-classpath", jar, *options, class_name],
        text=True,
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT,
        check=False,
    )
    return result.stdout


def annotation(message: str) -> None:
    message = message.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
    print("::notice::" + message[:24000])


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit("usage: inspect_paper.py MAPPED_SERVER_JAR")
    jar = sys.argv[1]
    if not Path(jar).is_file():
        print("::notice::Mapped server jar not found: " + jar)
        return

    for class_name in CLASSES:
        declarations = javap(jar, class_name, "-p")
        text = declarations
        if class_name.endswith(("StateHolder", "StateDefinition")):
            bytecode = javap(jar, class_name, "-c", "-p")
            lines = bytecode.splitlines()
            selected: list[str] = []
            pattern = re.compile(
                r"getNullableValue|getValues|propertyValues|setValueInternal|initializeNeighbors|"
                r"lambda|createSinglePropertyStates|createMultiPropertyStates|forEach|initStateTables"
            )
            for index, line in enumerate(lines):
                if pattern.search(line):
                    selected.extend(lines[max(0, index - 2) : min(len(lines), index + 8)])
            text += "\n\nSelected bytecode:\n" + "\n".join(selected)
        annotation("Inspecting " + class_name + "\n" + text)


if __name__ == "__main__":
    main()
