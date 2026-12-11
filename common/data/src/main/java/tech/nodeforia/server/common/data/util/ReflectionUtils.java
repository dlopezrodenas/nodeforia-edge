// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.util;

import tech.nodeforia.server.common.data.rule.RuleNodeType;

import java.lang.annotation.Annotation;

@SuppressWarnings("unchecked")
public class ReflectionUtils {

    private ReflectionUtils() {}

    public static <T> T getAnnotationProperty(String targetType, String annotationType, String property) throws Exception {
        Class<Annotation> annotationClass = (Class<Annotation>) Class.forName(annotationType);
        Annotation annotation = RuleNodeType.loadClass(targetType).getAnnotation(annotationClass);
        return (T) annotationClass.getDeclaredMethod(property).invoke(annotation);
    }

}
