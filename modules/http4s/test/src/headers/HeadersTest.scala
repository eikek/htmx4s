package htmx4s.http4s.headers

import org.http4s.Header

import munit.FunSuite

class HeadersTest extends FunSuite:

  def roundtrip[A](a: A)(using h: Header[A, ?]): Unit =
    assertEquals(h.parse(h.value(a)), Right(a))

  test("HxSource parse tag and id"):
    assertEquals(HxSource.parse("button#submit"), Right(HxSource("button", "submit")))

  test("HxSource parse tag only"):
    assertEquals(HxSource.parse("form"), Right(HxSource("form", None)))

  test("HxSource parse decodes id"):
    assertEquals(HxSource.parse("input#my%20input"), Right(HxSource("input", "my input")))

  test("HxSource parse normalizes tag to lower case"):
    assertEquals(HxSource.parse("INPUT#search"), Right(HxSource("input", "search")))

  test("HxSource parse fails without tag"):
    assert(HxSource.parse("#search").isLeft)
    assert(HxSource.parse("").isLeft)

  test("HxSource roundtrip"):
    roundtrip(HxSource("input", "search input"))
    roundtrip(HxSource("div", None))

  test("HxTarget parse and roundtrip"):
    assertEquals(HxTarget.parse("div#results"), Right(HxTarget("div", "results")))
    roundtrip(HxTarget("table", None))

  test("HxRequestType"):
    assertEquals(HxRequestType.parse("full"), Right(HxRequestType.Full))
    assertEquals(HxRequestType.parse("partial"), Right(HxRequestType.Partial))
    assert(HxRequestType.parse("other").isLeft)
    HxRequestType.values.foreach(roundtrip)

  test("HxTrigger events"):
    assertEquals(HxTrigger.events("a", "b").value, "a, b")
    roundtrip(HxTrigger("""{"notification":"Saved"}"""))
