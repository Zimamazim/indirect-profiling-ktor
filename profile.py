# with open("test_suit.txt", "r") as fd:
#     test_suit = eval(fd.read())
#
import subprocess
import datetime
import os
import os.path
#
# os.system("rm -rf profiler_output/*")
#
# for module, test in test_suit:
#     print("Profiling", test, "from", module)
#     for platform in ("jvm", "linuxX64"):
#         profile_cmd(["./gradlew", module + f":{platform}Test", "--tests", test],
#                     iterations=1000,
#                     timeout=600,)

# TODO Check for sysctl settings
# TODO Output ProfilerTestEngine confirmation to log
# TODO Output current git state
# TODO Save build artefacts
        
def profile_cmd(cmd: list[str], *, iterations: int, timeout: int,
                output: str, asprof_cmd: str, wdir: str, jvm_args: str):
    output = os.path.abspath(output)
    os.makedirs(os.path.dirname(output), exist_ok=True)
    os.chdir(wdir)
    asprof_args = []
    asprof_kwargs = {"file": output + ".jfr"}
    for arg in asprof_cmd.split(","):
        if "=" in arg:
            k, v = arg.split("=")
            asprof_kwargs[k] = v
        else:
            asprof_args.append(arg)
    env = {
        "TEST_ITERATIONS": str(iterations),
        "ASPROF_COMMAND": ",".join([*asprof_args, *["{}={}".format(*x) for x in asprof_kwargs.items()]]),
        "JVM_ARGS": jvm_args
    }
    try:
        res = subprocess.run(cmd, env=env, capture_output=True, timeout=timeout)
        res.exit = str(res.returncode)
    except subprocess.TimeoutExpired as e:
        res = e
        res.exit = "TIMEOUT"
        if res.stderr is None: res.stderr = b"None\n"
        if res.stdout is None: res.stdout = b"None\n"

    with open(output + ".log", "w") as fd:
        fd.write(res.exit + "\n")
        fd.write("---PARAMS---\n")
        fd.write(str(cmd) + "\n")
        for item in env.items():
            fd.write("{}={}\n".format(*item))
        fd.write("---STDERR---\n")
        fd.write(res.stderr.decode("utf-8"))
        fd.write("---STDOUT---\n")
        fd.write(res.stdout.decode("utf-8"))

if __name__ == "__main__":
    import argparse
    parser = argparse.ArgumentParser()
    parser.add_argument("-i", "--iterations", type=int, default=1000)
    parser.add_argument("-t", "--timeout", type=int, default=600)
    parser.add_argument("-o", "--output", type=str)
    parser.add_argument("--asprof-cmd", type=str, default="start")
    parser.add_argument("--jvm-args", type=str, default="")
    parser.add_argument("--wdir", type=str, default=".")
    args, cmd = parser.parse_known_args()
    args.cmd = cmd
    if args.output is None:
        args.output = "adhoc-measurement-%T"
    symlink = None
    if "%T" in args.output:
        symlink = args.output.replace("%T", "last")
        args.output = args.output.replace(
            "%T",
            datetime.datetime.now().isoformat(timespec="seconds"),
       )
    print(vars(args))
    profile_cmd(**vars(args))
    if symlink is not None:
        for ext in [".jfr", ".log"]:
            if os.path.islink(symlink + ext):
                os.remove(symlink + ext)
            os.symlink(args.output + ext, symlink + ext)
