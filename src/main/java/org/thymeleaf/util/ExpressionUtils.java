/*
 * =============================================================================
 *
 *   Copyright (c) 2011-2022, The THYMELEAF team (http://www.thymeleaf.org)
 *
 *   Licensed under the Apache License, Version 2.0 (the "License");
 *   you may not use this file except in compliance with the License.
 *   You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 *   Unless required by applicable law or agreed to in writing, software
 *   distributed under the License is distributed on an "AS IS" BASIS,
 *   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *   See the License for the specific language governing permissions and
 *   limitations under the License.
 *
 * =============================================================================
 */

package org.thymeleaf.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ExpressionUtils {

    private static final Set<String> BLACKLISTED_CLASS_NAME_PREFIXES =
            new HashSet<String>(Arrays.asList(
                    "java.lang.Runtime", "java.lang.Thread", "java.lang.Class", "java.lang.ClassLoader",
                    "java.lang.Runnable", "java.lang.reflect.Executable",
                    "java.util.concurrent.Future", "java.util.concurrent.FutureTask",
                    "java.util.concurrent.RunnableFuture", "java.util.concurrent.ListenableFuture",
                    "java.util.concurrent.Executor",
                    "java.sql.DriverManager"));

    private static final Set<String> BLOCKED_TYPE_REFERENCE_PACKAGE_NAME_PREFIXES =
            new HashSet<String>(Arrays.asList(
                    "com.zaxxer.hikari.", "com.fasterxml.jackson.", "tools.jackson.",
                    "groovy.", "io.netty.", "kotlin.",
                    "org.apache.tomcat.jdbc.", "org.apache.commons.dbcp2.",
                    "org.apache.commons.lang.reflect.", "org.apache.commons.lang3.reflect.",
                    "org.apache.logging.",
                    "org.codehaus.groovy.", "org.eclipse.jetty.", "org.glassfish.",
                    "org.jboss.", "org.jetbrains.kotlin.", "org.jruby.", "org.junit.",
                    "org.mortbay.jetty.", "org.python.", "org.springframework.", "scala."));



    public static String normalize(final String expression, boolean normalizeCase) {
        if (expression == null) {
            return null;
        }
        final String exp = (normalizeCase ? expression.toLowerCase() : expression);
        StringBuilder strBuilder = null;
        final int expLen = exp.length();
        char c;
        for (int i = 0; i < expLen; i++) {
            c = exp.charAt(i);
            if (c != '\n' && (c < '\u0020' || (c >= '\u007F' && c <= '\u009F') || Character.isWhitespace(c))) {
                if (strBuilder == null) {
                    strBuilder = new StringBuilder(expLen);
                    strBuilder.append(exp, 0, i);
                }
                if (Character.isWhitespace(c)) {
                    // For whitespaces (non-linefeed), we are simplifying to a regular whitespace char
                    strBuilder.append(' ');
                }
            } else if (strBuilder != null) {
                strBuilder.append(c);
            }
        }
        return strBuilder == null ? exp : strBuilder.toString();
    }



    public static boolean isTypeAllowed(final String typeName) {
        Validate.notNull(typeName, "Type name cannot be null");
        final int i0 = typeName.indexOf('.');
        if (i0 >= 0) {
            final String package0 = typeName.substring(0, i0);
            if ("java".equals(package0)) { // This is the only prefix that might be blacklisted
                for (final String prefix : BLACKLISTED_CLASS_NAME_PREFIXES) {
                    if (typeName.startsWith(prefix)) {
                        return false;
                    }
                }
            }
        }
        // This is safe assuming we have disabled the capability of calling "java.lang" classes without package
        return true;
    }



    // Only for naming a type in an expression. isTypeAllowed() also guards method calls, and these
    // prefixes must not reach those: it would forbid every call on a Spring or Jackson object.
    public static boolean isTypeForbidden(final String typeName) {
        Validate.notNull(typeName, "Type name cannot be null");
        final String normalizedTypeName = normalize(typeName, false);
        if (!isTypeAllowed(normalizedTypeName)) {
            return true;
        }
        for (final String prefix : BLOCKED_TYPE_REFERENCE_PACKAGE_NAME_PREFIXES) {
            if (normalizedTypeName.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }



    public static List<String> getBlacklist() {
        final List<String> blacklist = new ArrayList<String>();
        blacklist.addAll(BLACKLISTED_CLASS_NAME_PREFIXES);
        return blacklist;
    }


    private ExpressionUtils() {
        super();
    }

}
