package org.codehaus.mojo.buildhelper;

/*
 * The MIT License
 *
 * Copyright (c) 2004, The Codehaus
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in
 * the Software without restriction, including without limitation the rights to
 * use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies
 * of the Software, and to permit persons to whom the Software is furnished to do
 * so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

import bsh.EvalError;
import bsh.Interpreter;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.settings.Settings;

/**
 * Define one or many properties as a result of a Beanshell script invocation. The script sees these variables:
 * <ul>
 * <li><code>project</code>: the actual Maven project,</li>
 * <li><code>session</code>: the executing <code>MavenSession</code>,</li>
 * <li><code>settings</code>: the executing <code>Settings</code>.</li>
 * <li><code>log</code>: the logger of the Mojo (see {@link org.apache.maven.plugin.AbstractMojo#getLog()}).</li>
 * </ul>
 *
 * @author Hervé Boutemy
 * @since 1.8
 * @deprecated BeanShell is no longer maintained and this goal will be removed in a future major version. To compute a
 *             property with a script, use the <code>eval</code> goal of the Maven Scripting Plugin with a JSR-223
 *             script engine such as Groovy, and set it with
 *             <code>project.getProperties().setProperty(name, value)</code>; that goal gives the script
 *             <code>project</code> and <code>log</code> only. For simple cases, use
 *             <code>build-helper:regex-property</code> or <code>build-helper:regex-properties</code>.
 */
@Deprecated
@Mojo(name = "bsh-property", defaultPhase = LifecyclePhase.VALIDATE, threadSafe = true)
public class BeanshellPropertyMojo extends AbstractDefinePropertyMojo {
    @Parameter(required = true)
    private String source;

    /**
     * List of property names to get from script context after execution. Can be omitted if no property needs to be
     * defined, just the script execution.
     */
    @Parameter
    private String[] properties;

    /**
     * The Maven Session.
     */
    @Parameter(readonly = true, defaultValue = "${session}")
    private MavenSession mavenSession;

    /**
     * The Maven Settings.
     */
    @Parameter(readonly = true, defaultValue = "${settings}")
    private Settings settings;

    /**
     * Main plugin execution
     */
    @Override
    public void execute() throws MojoFailureException {
        getLog().warn("The bsh-property goal is deprecated and will be removed in a future major version, as BeanShell"
                + " is no longer maintained: use the eval goal of the Maven Scripting Plugin, or"
                + " build-helper:regex-property and build-helper:regex-properties for simple cases.");

        Interpreter interpreter = new Interpreter();

        set(interpreter, "project", getProject());
        set(interpreter, "session", mavenSession);
        set(interpreter, "settings", settings);
        set(interpreter, "log", getLog());

        try {
            interpreter.eval(source);
        } catch (EvalError ee) {
            MojoFailureException mfe =
                    new MojoFailureException("error during Beanshell script execution: " + ee.getMessage());
            mfe.initCause(ee);
            throw mfe;
        }

        if (properties != null) {
            for (String property : properties) {
                Object value;
                try {
                    value = interpreter.get(property);

                    if (value != null) {
                        defineProperty(property, value.toString());
                    }
                } catch (EvalError ee) {
                    MojoFailureException mfe = new MojoFailureException(
                            "cannot get Beanshell global variable '" + property + "': " + ee.getMessage());
                    mfe.initCause(ee);
                    throw mfe;
                }
            }
        }
    }

    private void set(Interpreter interpreter, String name, Object value) throws MojoFailureException {
        try {
            interpreter.set(name, value);
        } catch (EvalError ee) {
            MojoFailureException mfe = new MojoFailureException(
                    "cannot define Beanshell global variable '" + name + "': " + ee.getMessage());
            mfe.initCause(ee);
            throw mfe;
        }
    }
}
