/*
 * Copyright 2021-2026 original authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.micronaut.graphql.tools.visitor;

import com.google.devtools.ksp.symbol.ClassKind;
import io.micronaut.inject.ast.EnumConstantElement;
import io.micronaut.kotlin.processing.visitor.KotlinEnumConstantNativeElement;

/** The native symbol kind distinguishes enum entries from nested declarations that Micronaut's KSP enum element also returns. */
final class KspElements {

    private KspElements() {
    }

    static boolean isEnumEntry(EnumConstantElement element) {
        return !(element.getNativeType() instanceof KotlinEnumConstantNativeElement nativeConstant)
                || nativeConstant.getDeclaration().getClassKind() == ClassKind.ENUM_ENTRY;
    }
}
