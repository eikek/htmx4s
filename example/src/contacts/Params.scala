package htmx4s.example.contacts

import org.http4s.dsl.impl.OptionalMultiQueryParamDecoderMatcher
import org.http4s.dsl.impl.OptionalQueryParamDecoderMatcher
import org.http4s.dsl.impl.QueryParamDecoderMatcher

object Params:

  object Query extends OptionalQueryParamDecoderMatcher[String]("q")

  object Page extends OptionalQueryParamDecoderMatcher[Int]("page")

  object Email extends QueryParamDecoderMatcher[String]("email")

  object IdOpt extends OptionalQueryParamDecoderMatcher[Long]("id")

  /** The checkboxes of the contact table. htmx 4 sends them as query parameters for
    * DELETE.
    */
  object SelectedId extends OptionalMultiQueryParamDecoderMatcher[Long]("selectedId[]")
