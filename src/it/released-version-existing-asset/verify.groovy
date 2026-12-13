def text = new File(basedir, "build.log").getText("utf-8")

// the highest release in repo/localhost/released-version-existing-asset/maven-metadata.xml
assert text.contains('define property myReleasedVersion.version = "1.4.2"')
assert text.contains('define property myReleasedVersion.majorVersion = "1"')
assert text.contains('define property myReleasedVersion.minorVersion = "4"')
assert text.contains('define property myReleasedVersion.incrementalVersion = "2"')
