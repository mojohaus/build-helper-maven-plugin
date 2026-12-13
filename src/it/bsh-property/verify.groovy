def props = new Properties()
new File(basedir, 'target/classes/bsh.properties').withInputStream { props.load(it) }
assert props.getProperty('name') == 'bsh-property IT'
assert new File(props.getProperty('root')).canonicalFile == basedir.canonicalFile
assert !props.getProperty('local').contains('${')
