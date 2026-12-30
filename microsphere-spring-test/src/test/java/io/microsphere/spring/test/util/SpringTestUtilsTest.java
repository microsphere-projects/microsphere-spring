/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.microsphere.spring.test.util;

import org.junit.jupiter.api.Test;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.concurrent.atomic.AtomicReference;

import static io.microsphere.spring.test.util.SpringTestUtils.testInSpringContainer;
import static io.microsphere.util.ExceptionUtils.create;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * {@link SpringTestUtils} Test
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see SpringTestUtils
 * @since 1.0.0
 */
class SpringTestUtilsTest {

    @Test
    void testTestInSpringContainer() {
        testInSpringContainer(context -> {
            assertNotNull(context.getBean(SpringTestUtilsTest.class));
        }, SpringTestUtilsTest.class);
    }

    @Test
    void testTestInSpringContainerWithEnvironment() {
        testInSpringContainer((context, environment) -> {
            assertNotNull(context.getBean(SpringTestUtilsTest.class));
            assertNotNull(environment);
        }, SpringTestUtilsTest.class);
    }

    @Test
    void testTestInSpringContainerOnFailed() {
        assertThrows(RuntimeException.class, () -> testInSpringContainer(context -> {
            throw create(Throwable.class);
        }, SpringTestUtilsTest.class));
    }

    @Test
    void testTestInSpringContainerClosesContextOnFailure() {
        AtomicReference<ConfigurableApplicationContext> contextRef = new AtomicReference<>();
        assertThrows(RuntimeException.class, () -> testInSpringContainer(context -> {
            contextRef.set(context);
            throw new IllegalStateException("boom");
        }, SpringTestUtilsTest.class));
        assertNotNull(contextRef.get());
        assertFalse(contextRef.get().isActive());
    }

    @Test
    void testTestInSpringContainerPreservesAssertionError() {
        AtomicReference<ConfigurableApplicationContext> contextRef = new AtomicReference<>();
        AssertionError error = new AssertionError("expected failure");
        AssertionError thrown = assertThrows(AssertionError.class, () -> testInSpringContainer(context -> {
            contextRef.set(context);
            throw error;
        }, SpringTestUtilsTest.class));
        assertSame(error, thrown);
        assertNotNull(contextRef.get());
        assertFalse(contextRef.get().isActive());
    }
}
