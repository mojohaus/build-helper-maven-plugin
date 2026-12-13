def text = new File(basedir, "build.log").getText("utf-8")

assert text.contains("No released version found.")
assert !text.contains("define property myReleasedVersion.version")
