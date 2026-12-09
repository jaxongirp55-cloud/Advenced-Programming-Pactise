"""Standard-library checks for the P02 exercise."""

from __future__ import annotations

import importlib.util
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

P02_ROOT = Path(__file__).resolve().parents[1]


def load_module(path: Path, module_name: str):
    spec = importlib.util.spec_from_file_location(module_name, path)
    if spec is None or spec.loader is None:
        raise RuntimeError(f"Cannot load module from {path}")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


class ChildProgramTests(unittest.TestCase):
    def test_bounded_cpu_work_returns_non_negative_count(self) -> None:
        module = load_module(P02_ROOT / "starter" / "child.py", "p02_starter_child")
        self.assertGreaterEqual(module.bounded_cpu_work(0.01), 0)

    def test_bounded_cpu_work_rejects_negative_duration(self) -> None:
        module = load_module(P02_ROOT / "starter" / "child.py", "p02_starter_child_negative")
        with self.assertRaises(ValueError):
            module.bounded_cpu_work(-0.1)

    def test_starter_and_changed_exit_code_constants(self) -> None:
        starter = load_module(P02_ROOT / "starter" / "child.py", "p02_starter_constant")
        changed = load_module(P02_ROOT / "changed" / "child.py", "p02_changed_constant")
        self.assertEqual(starter.EXIT_CODE, 7)
        self.assertEqual(changed.EXIT_CODE, 0)

    def _run_variant(self, variant: str, expected_code: int) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            temp_root = Path(tmp)
            (temp_root / variant).mkdir()
            (temp_root / "output").mkdir()
            for name in ("parent.py", "child.py"):
                source = P02_ROOT / variant / name
                (temp_root / variant / name).write_text(source.read_text(encoding="utf-8"), encoding="utf-8")
            result = subprocess.run(
                [sys.executable, str(temp_root / variant / "parent.py")],
                input="\n", text=True, capture_output=True, timeout=10, check=False,
            )
            self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
            self.assertIn(f"child exit code was {expected_code}", result.stdout)
            saved = temp_root / "output" / "child-result.txt"
            self.assertTrue(saved.exists())
            self.assertIn(f"requested_exit_code={expected_code}", saved.read_text(encoding="utf-8"))

    def test_starter_exit_code_7_parent_reports_intentional_result(self) -> None:
        self._run_variant("starter", 7)

    def test_changed_exit_code_0_parent_reports_zero(self) -> None:
        self._run_variant("changed", 0)


if __name__ == "__main__":
    unittest.main(verbosity=2)
