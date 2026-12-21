# 0034 — A link away from a figure disqualifies it only when nothing describes it

Date: 2026-12-21
Stage: 9 — Figures
Status: accepted

## Context

A Substack post (`javarevisited.substack.com/p/distributed-locks-explained-visually`) logged
`imagesSeen=12 candidates=0 selected=0`: every figure in the article was rejected as
`linked-image`. The post contains nine full-width images, six of them hand-drawn diagrams of
exactly the kind figure extraction exists to read.

The rule doing the rejecting came from 0030, which follows an `<a>` whose href is itself an
image file (a thumbnail linked to its full-size original) and rejects the rest as links
*away* from the figure. On this post the hrefs are neither: all nine images are wrapped in
the author's affiliate links — `bytebytego.com/pricing?fpr=javarevisited`,
`codinggopher.com/?ref=javarevisited`. Authors monetise their own diagrams. The link target
says nothing about whether the image is editorial content, so the rule was keying on the one
attribute of this markup that carries no information.

What did separate the two classes was description. The six diagrams carry alt text written
for the argument — `NX gives mutual exclusion, PX gives a lease, the value identifies the
owner`; the three sponsor banners carry `alt=""`. The post has no `<figcaption>` at all
(eighteen `captioned-image-container` divs, zero captions), so alt is the only markup signal
Substack offers.

## Decision

`linked` stops being a rejection on its own and becomes one only for an image that nothing
describes: `rejectionReason(image, imageUrl, linked && markup == null, minDimension)`, where
`markup` is the existing `usableMarkup(caption, alt, …)` — non-null only for a meaningful
caption or alt. Applied to both the HTML and the Jina-markdown routes, which meet the same
shape (`[![alt](img)](href)`) on the same post.

No new heuristic and no new signal: the discriminator was already computed one line above for
the `[Figure: …]` placeholder.

Measured on the real page through the full `ArticleExtractor`: four diagrams selected at
scores 14.95–14.92, the three `alt=""` banners still cut as `linked-image`, avatars still cut
on `linked-image` and `width-below-200`, and two further real diagrams held back by
`maxPerArticle=4` rather than by the rule.

## Alternatives

**Demote `linked` to a score penalty.** The principled shape — one ranking system, no hard
gates, and the workbench would show the penalty in the breakdown. Rejected for now on two
counts: it widens `ExtractedFigureDecision.Score` from seven components to eight, which
touches the record, `zero()`, the workbench JS and the tests; and it admits adverts to the
candidate pool, where on a post with four or fewer images a banner can win a vision slot and
be narrated as article content. The gate keeps them out entirely.

**Drop the rule.** Smallest diff, and `min-dimension` already catches the junk it was partly
guarding — the avatars on this post are rejected twice over. Rejected because it also readmits
every homepage-linked logo and header image above 200px on sites where that rule is the only
thing holding them back.

**Model the advert explicitly** — an anchor leaving the article's host *plus* no meaningful
alt or caption scores as an advert. Names the actual thing, and would survive an advert that
carries alt text. Rejected as more heuristic than the evidence supports: one post, and the
host comparison adds a signal that has not been measured.

## Consequences

This leans on alt text, which 0029 explicitly falsified as a *ranking* signal — the
decorative hero in that measurement pass carried rich, descriptive alt and vision returned
`NONE`. The two uses are not the same (a gate on the linked path, not a weight in the sort),
but the known failure mode follows directly: a decorative hero with good alt, wrapped in a
sponsor link, now reaches the candidate pool where it used to be cut for free. Vision `NONE`
remains the last line of defence, and it costs an image call to get there.

The inverse case is now the silent one. A genuine diagram with an empty alt, no caption and a
link away is still rejected as `linked-image`, and on this post that is indistinguishable
from the three banners — the rule gets them right together or wrong together. Two of the
nine images here are in that bucket and were not independently verified to be adverts.

`usableMarkup` returning null also means those images leave an empty `[Figure: ]` and vanish
from the narrated text with no trace, which is a separate gap this entry does not close.
