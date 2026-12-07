"""
Publish this fork to GitHub as its own repository.

The fork currently tracks the upstream Continuum repository as `origin`; publishing means
adding a second remote and pushing to it, never rewriting the upstream history. Run this
from anywhere; it only touches `git remote` and pushes.

    python tools/pack/publish_repo.py --owner <github-user> --name hbm-ntm-new-times
    python tools/pack/publish_repo.py --owner me --name ntm-port --dry-run

`--dry-run` prints the commands and checks that `gh` is authenticated, without changing
anything. Without `gh` installed it prints the manual steps instead (create the repo in
the browser, then push).

Nothing is published without `--yes`: the command refuses to run blind, because pushing a
GPL fork to the wrong account is not something to discover afterwards.
"""

import argparse
import shutil
import subprocess
import sys
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]


def run(args, dry=False):
    print("  $ " + " ".join(args))
    if dry:
        return 0, ""
    p = subprocess.run(args, cwd=REPO, capture_output=True, text=True)
    if p.stdout.strip():
        print("    " + p.stdout.strip().replace("\n", "\n    "))
    if p.returncode != 0 and p.stderr.strip():
        print("    ! " + p.stderr.strip().replace("\n", "\n    "))
    return p.returncode, (p.stdout or "") + (p.stderr or "")


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--owner", help="GitHub user or org that will own the repo")
    ap.add_argument("--name", default="hbm-ntm-new-times", help="repository name")
    ap.add_argument("--private", action="store_true")
    ap.add_argument("--dry-run", action="store_true")
    ap.add_argument("--yes", action="store_true", help="actually create and push")
    args = ap.parse_args()

    if not (REPO / ".git").is_dir():
        print(f"not a git repository: {REPO}")
        return 1
    if not args.owner:
        print("pass --owner <github-user> (the account that will own the fork)")
        return 1

    remote = "fork"
    url = f"https://github.com/{args.owner}/{args.name}.git"

    print("remotes:")
    run(["git", "remote", "-v"], dry=True)
    print(f"\nplan: create github.com/{args.owner}/{args.name} and push 'main' to it as remote '{remote}'")
    print(f"      {url}")

    has_gh = shutil.which("gh") is not None
    if not has_gh:
        print("\n`gh` is not installed. Do it by hand:")
        print(f"  1. create https://github.com/new?name={args.name} (owner {args.owner}, licence GPL-3.0)")
        print(f"  2. git remote add {remote} {url}")
        print(f"  3. git push -u {remote} main")
        return 0

    if args.dry_run:
        print("\n`gh` found; dry run, not creating anything.")
        run(["gh", "auth", "status"], dry=True)
        return 0

    if not args.yes:
        print("\nrefusing to publish without --yes (this creates a public repo and pushes the whole history)")
        return 2

    rc, _ = run(["gh", "repo", "create", f"{args.owner}/{args.name}",
                 "--public" if not args.private else "--private",
                 "--description",
                 "HBM's Nuclear Tech Mod 1.7.10 (X5894) ported to Minecraft 1.20.1 Fabric",
                 "--source", str(REPO), "--remote", remote, "--push"])
    if rc != 0:
        print("\n`gh repo create` failed; if the repo already exists, add the remote and push:")
        print(f"  git remote add {remote} {url}")
        print(f"  git push -u {remote} main")
        return rc
    run(["git", "remote", "-v"], dry=True)
    print("\ndone")
    return 0


if __name__ == "__main__":
    sys.exit(main())
