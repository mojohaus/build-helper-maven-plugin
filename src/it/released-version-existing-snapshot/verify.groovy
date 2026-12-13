def text = new File(basedir, "build.log").getText("utf-8")

// the SNAPSHOT is resolved, but the released version is the highest release
assert text =~ /Resolved versions: \[.*1\.2-SNAPSHOT.*\]/
assert text.contains("Released version: 1.1")
assert text.contains('define property myReleasedVersion.version = "1.1"')
