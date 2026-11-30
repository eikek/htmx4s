package htmx4s.constants

import scala.concurrent.duration.*

import htmx4s.constants.SwapModifier.*

import munit.FunSuite

class SwapValueTest extends FunSuite:

  def roundtrip(v: SwapValue): Unit =
    assertEquals(SwapValue.parse(v.render), Right(v))

  test("style only"):
    assertEquals(SwapValue.parse("outerHTML"), Right(SwapValue(SwapStyle.OuterHtml)))
    assertEquals(SwapValue(SwapStyle.InnerMorph).render, "innerMorph")

  test("all styles roundtrip"):
    SwapStyle.values.foreach(s => roundtrip(SwapValue(s)))

  test("style aliases"):
    assertEquals(SwapStyle.fromString("before"), Right(SwapStyle.BeforeBegin))
    assertEquals(SwapStyle.fromString("after"), Right(SwapStyle.AfterEnd))
    assertEquals(SwapStyle.fromString("prepend"), Right(SwapStyle.AfterBegin))
    assertEquals(SwapStyle.fromString("append"), Right(SwapStyle.BeforeEnd))
    assert(SwapStyle.fromString("sideways").isLeft)

  test("modifiers only"):
    assertEquals(SwapValue.parse("show:none"), Right(SwapValue.modifiers(Show.none)))
    assertEquals(
      SwapValue.modifiers(Scroll(ScrollPosition.Bottom)).render,
      "scroll:bottom"
    )

  test("render style and modifiers"):
    val v = SwapValue.of(
      SwapStyle.InnerHtml,
      Swap(1.second),
      Settle(200.millis),
      Transition(),
      Show.top,
      ShowTarget("#other")
    )
    assertEquals(
      v.render,
      "innerHTML swap:1000ms settle:200ms transition:true show:top showTarget:#other"
    )

  test("selectors with spaces are quoted"):
    assertEquals(
      ScrollTarget("closest .container").render,
      "scrollTarget:'closest .container'"
    )
    assertEquals(Target("#a").render, "target:#a")
    assertEquals(Target("[name='x']").render, """target:"[name='x']"""")

  test("parse quoted selectors"):
    assertEquals(
      SwapValue.parse("innerHTML scroll:top scrollTarget:'closest .container'"),
      Right(
        SwapValue.of(
          SwapStyle.InnerHtml,
          Scroll(ScrollPosition.Top),
          ScrollTarget("closest .container")
        )
      )
    )
    assertEquals(
      SwapValue.parse("""outerHTML showTarget:"closest div""""),
      Right(SwapValue.of(SwapStyle.OuterHtml, ShowTarget("closest div")))
    )

  test("parse bare key as true"):
    assertEquals(
      SwapValue.parse("innerHTML swapEmpty"),
      Right(SwapValue.of(SwapStyle.InnerHtml, SwapEmpty(true)))
    )

  test("parse durations"):
    assertEquals(SwapModifier.fromString("swap:1s"), Right(Swap(1.second)))
    assertEquals(SwapModifier.fromString("settle:200ms"), Right(Settle(200.millis)))
    assertEquals(SwapModifier.fromString("settle:200"), Right(Settle(200.millis)))

  test("parse booleans"):
    assertEquals(SwapModifier.fromString("focusScroll:true"), Right(FocusScroll(true)))
    assertEquals(SwapModifier.fromString("strip:false"), Right(Strip(false)))
    assertEquals(SwapModifier.fromString("ignoreTitle:true"), Right(IgnoreTitle()))
    assert(SwapModifier.fromString("strip:maybe").isLeft)

  test("parse comma separated modifiers"):
    assertEquals(
      SwapValue.parse("beforeend scroll:bottom, transition:false"),
      Right(
        SwapValue.of(
          SwapStyle.BeforeEnd,
          Scroll(ScrollPosition.Bottom),
          Transition(false)
        )
      )
    )

  test("htmx 2 syntax is rejected"):
    assert(SwapValue.parse("innerHTML show:#other:top").isLeft)
    assert(SwapValue.parse("innerHTML focus-scroll:true").isLeft)

  test("invalid values"):
    assert(SwapValue.parse("innerHTML target:'#a").isLeft)
    assert(SwapValue.parse("sideways").isLeft)
    assert(SwapValue.parse("innerHTML show:middle").isLeft)
    assert(SwapValue.parse("innerHTML bogus:1").isLeft)

  test("roundtrip all modifiers"):
    roundtrip(
      SwapValue.of(
        SwapStyle.OuterMorph,
        Transition(false),
        Swap(5.millis),
        Settle(1.second),
        IgnoreTitle(),
        Scroll(ScrollPosition.Top),
        ScrollTarget("window"),
        Show.bottom,
        ShowTarget("closest .box, .other"),
        FocusScroll(false),
        Target("#results"),
        Strip(true),
        SwapEmpty(false)
      )
    )
