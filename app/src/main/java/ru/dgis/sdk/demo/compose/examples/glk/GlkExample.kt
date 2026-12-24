package ru.dgis.sdk.demo.compose.examples.glk

import ru.dgis.sdk.demo.R
import ru.dgis.sdk.demo.compose.ComposeExample
import ru.dgis.sdk.demo.compose.ComposeExampleTopic

val GlkExample = ComposeExample(
    id = "glk",
    title = "GLK example",
    summary = R.string.compose_example_glk_summary,
    description = R.string.compose_example_glk_description,
    topic = ComposeExampleTopic.Navigation
) {
    GlkScreen(mapViewModel, sdkContext, mapOptions)
}
