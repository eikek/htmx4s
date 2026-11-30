# htmx4s

This is a scala (3) library aiming to make working with htmx more
convenient.

The `example` project builds the contact demo application from the
[htmx book](https://hypermedia.systems/a-web-1-0-application/) using
this library. Please have a look at the code of the `example` for
getting an idea how this library can be used.

It is comprised of the following modules:

## htmx4s-constants

This module has no dependencies and simply provides constants around
htmx vocabulary as scala values. Using it you can use symbols instead
of strings.

The htmx markdown documentation is used to generate code. It also adds
corresponding paragraphs as scala-doc, so the documentation for each
htmx value is readily available in the IDE.

This module contains traits that have all htmx attributes, events,
request/response header names and classes as scala values.

```
"com.github.eikek" %% "htmx4s-constants" % "$VERSION"
```

## htmx4s-scalatags

Provides attribute definitions for htmx. Importing the custom `Bundle`
gives access to all the htmx attributes.

The htmx markdown documentation is also used here to generate code.

```
"com.github.eikek" %% "htmx4s-scalatags" % "$VERSION"
```


## htmx4s-http4s

Provides htmx header definitions for http4s, a small dsl extension for
htmx operations and some other small utilities.

sbt:
```
"com.github.eikek" %% "htmx4s-http4s" % "$VERSION"
```

Additionally, the `http4s-scalatags` utility library is probably
useful to include as well:

```
"org.http4s" %% "http4s-scalatags" % "version"
```


# Upgrading from 0.5.x (htmx 2) to 0.6.0 (htmx 4)

Starting with 0.6.0, htmx4s supports htmx 4 only. Use 0.5.x for
htmx 2. htmx 4 is a large release: besides renames, it changes how htmx behaves at runtime. The compiler finds
the renamed and removed parts of the htmx4s API, but not the behavior
changes, so test the application in a browser after it compiles again.

Read the htmx documentation first. Note that the htmx 4 documentation
is at [four.htmx.org](https://four.htmx.org/docs/), while `htmx.org`
still shows htmx 2.

- [What's new in htmx 4](https://four.htmx.org/docs/whats-new-in-htmx-4/):
  the full list of changes, renames and removals
- [Upgrade guide for LLMs](https://raw.githubusercontent.com/bigskysoftware/htmx/v4.0.2/dist/skills/htmx-upgrade-from-htmx2.md):
  a compact upgrade checklist from the htmx project. Use this version,
  the copy in htmx v4.0.0 has wrong event mappings.
- `npx htmx.org@4.0.2 upgrade-check` scans html and js files for htmx 2
  usage. It doesn't understand Scala code, but it helps with static
  html and javascript files.

The following lists what changes for code using htmx4s, in the order
it's best to go through it.

## 1. Fix compile errors

| htmx4s 0.5.x (htmx 2) | htmx4s 0.6.0 (htmx 4) |
|---|---|
| `HtmxCoreAttributes`, `HtmxAdditionalAttributes` | `HtmxAttributes` (both modules) |
| `attr.hxDisabledElt` | `attr.hxDisable` (see the warning below) |
| `attr.hxPrompt` | the `hx-prompt` extension, or `hx-on` |
| `attr.hxVars` | `attr.hxVals` with the `js:` prefix |
| `attr.hxParams` | the `htmx:config:request` event |
| `attr.hxRequest` | `attr.hxConfig` |
| `attr.hxExt`, `attr.hxDisinherit`, `attr.hxInherit`, `attr.hxHistory` | removed, see the htmx docs |
| removed event constants (e.g. `htmxLoad`, `htmxBeforeSend`, `htmxXhr*`) | see the [events table](https://four.htmx.org/docs/whats-new-in-htmx-4/#events) |
| `SwapModifier.Transition`, `SwapModifier.IgnoreTitle` (objects) | `Transition()`, `IgnoreTitle()` |
| `Show(pos, Some(selector))`, `Scroll(pos, Some(selector))` | `Show(Some(pos))` + `ShowTarget(selector)`, `Scroll(pos)` + `ScrollTarget(selector)` |
| `SwapValue(style, mods).style: SwapStyle` | `style: Option[SwapStyle]`, a value can have modifiers only |
| http4s: `HxTrigger` request header (the element id) | `HxSource(tag, id)`, sent as `tag#id` |
| http4s: `HxTarget(id)` | `HxTarget(tag, id)`, sent as `tag#id` |
| http4s: `HxTriggerName` | removed, use `HxSource` |
| http4s: `HxPrompt` | removed (comes with the `hx-prompt` extension) |
| http4s: `HxTriggerAfterSwap`, `HxTriggerAfterSettle` | removed, use `HxTrigger` |
| http4s: `req.headers.get[HxTrigger].whenIn(ids)(…)` | `req.headers.get[HxSource].whenIn(ids)(…)` |
| http4s: `varyHxTrigger` | `varyHxSource` |
| http4s: `LocationContext.handler` | removed, new: `selectOOB`, `push`, `replace` |
| http4s: `Webjar.htmx2` | `Webjar.htmxCurrent` |

`HxTrigger` still exists, but it is now the `HX-Trigger` *response*
header that triggers events on the client. New is the `HxRequestType`
request header (`full` or `partial`).

## 2. Check code that compiles but behaves differently

- **`hx-disable` changed its meaning.** The old `hx-disable` (don't
  process htmx on this element) is now `attr.hxIgnore`, and
  `attr.hxDisable` now means what `hx-disabled-elt` did. Rename
  `hxDisable` to `hxIgnore` *before* renaming `hxDisabledElt` to
  `hxDisable`.
- **Event constants have new values.** Constants like
  `HtmxEvents.htmxConfigRequest` or `htmxAfterSwap` keep their names
  but now contain the htmx 4 names (`htmx:config:request`,
  `htmx:after:swap`). Javascript using htmx 2 event names must be
  updated, and so must the `evt.detail` fields it reads.
- **Attributes are no longer inherited.** In htmx 2 every attribute on
  a parent element applied to all children. In htmx 4 this must be
  declared with `:inherited`. Most important is `hx-boost` on `body`:

  ```scala
  body(attr.hxBoost.inherited := true, …)
  ```

  Also look at `hx-target`, `hx-swap`, `hx-include`, `hx-confirm`,
  `hx-headers`, `hx-indicator` and `hx-vals` on elements that wrap
  other htmx elements.
- **Error responses are swapped.** htmx 4 swaps 4xx and 5xx responses
  as well. Use `hxStatus` to change this per element (see below).
  Responses that contain only out of band swaps no longer clear the
  target; add `SwapEmpty()` if it should be cleared.
- **`hx-delete` doesn't include the enclosing form**, and DELETE sends
  its values as query parameters instead of a request body. Add
  `attr.hxInclude := "closest form"` to the element and read the
  values from the query on the server.
- **`hx-swap` modifiers use a new syntax.** Values with spaces must be
  quoted, and the target of `show` and `scroll` moved to `showTarget`
  and `scrollTarget`. If `hx-swap` values are built with `SwapValue`
  and `SwapModifier`, they are rendered correctly. Check hand written
  strings, like `"innerHTML show:#other:top"`.
- **`HX-Source` and `HX-Target` contain the tag name**, e.g.
  `button#save`. Server code that reads these headers as plain strings
  must use `HxSource` and `HxTarget`.

## New helpers

The scalatags `Bundle` has helpers for the new attribute syntax:

```scala mdoc:compile-only
import htmx4s.constants.*
import htmx4s.constants.SwapModifier.*
import htmx4s.scalatags.Bundle.{*, given}

body(
  attr.hxBoost.inherited := true,
  div(
    attr.hxTarget.inherited := "#main",
    attr.hxInclude.inheritedAppend := ".filter",
    button(
      attr.hxPost := "/save",
      attr.hxInclude.append := "#extra",
      attr.hxSwap := SwapValue.of(SwapStyle.OuterHtml, Show.top, ShowTarget("closest .box")),
      hxStatus(422) := "target:#errors",
      hxStatus("5xx") := "swap:none",
      "Save"
    )
  )
)
```

And in http4s:

```scala mdoc:compile-only
import cats.effect.IO
import org.http4s.HttpRoutes
import htmx4s.http4s.Htmx4sDsl
import htmx4s.http4s.headers.*

object dsl extends Htmx4sDsl[IO]
import dsl.*

val routes = HttpRoutes.of[IO] {
  case req @ GET -> Root / "contacts" =>
    // the element id of HX-Source, response includes `Vary: HX-Source`
    req.headers.get[HxSource].whenIn(Set("search-input"))(Ok("rows"), Ok("page"))

  case POST -> Root / "contacts" =>
    Ok("saved").map(_.putHeaders(HxTrigger.events("contacts-changed")))
}
```

The `example` project uses htmx 4 and shows most of these changes in
a small application.


# The example contact app

The `example` folder contains a little application (from the [htmx
book](https://hypermedia.systems/a-web-1-0-application/))
demonstrating using this library. It based on the following idea:

- [http4s](https://http4s.org) as the http stack
- Htmx (and potentially more js stuff) is pulled in via
  [webjars](https://webjars.org)
  - A helper `WebjarRoute` provided by `htmx4s-http4s` allows to
    easily serve assets from webjars
- [Scalatags](https://com-lihaoyi.github.io/scalatags/) with
  `htmx4s-scalatags` for creating the html views
- [tailwindcss](https://tailwindcss.com) is used for styles, using
  their provided binary to create the final css file

JS and CSS is build by sbt via the `TailwindModule` and
`JavascriptModule`, respectively (in `project/module.mill`). The
resulting files will be copied into the location used by the webjar
standard and they can be served via the `WebjarRoute` as any other
webjar.

## Running the example

The `tailwindcss` binary and `terser` is required, as well as
[mill](https://mill-build.org/). If you have
[nix](https://nixos.org/nix) installed, you can run `nix develop` to
drop into a shell with everything ready.

Start the example server with:

```
mill example.run
```

Then go to `http://localhost:8888/ui/contacts` to try
out the contact app.
