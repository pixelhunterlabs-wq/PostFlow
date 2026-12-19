# Kalori Takip — Free / Premium release policy

Status: APPROVED TARGET PACKAGING; NOT YET LIVE. Do not enable access restrictions until billing verification is production-ready.

| Capability | Free | Premium |
|---|---|---|
| Calories and macros | Unlimited | Unlimited |
| Manual entry, catalog search, water and weight | Included | Included |
| Food photo AI | 5 analyses/month (UTC) | 100 analyses/month (UTC) |
| Native speech multi-food entry | Not available after launch | Unlimited |
| Barcode scanning / Open Food Facts | Not available after launch | Unlimited |
| Ads | Ad-supported after AdMob integration | No ads |
| Advanced reports, weight charts, smart goals | Not available | Included |

## Release gate
- `PremiumBillingConfig.SALES_ENABLED = false`: Google Play checkout remains disabled. Do not turn it on until Play products, purchase verification, restore/renewal/cancellation and test purchases succeed.
- For now native voice and barcode stay available for QA, irrespective of account tier. Their production gates must be implemented at both entry and save/lookup time only when subscriptions can be purchased.
- Implement and test AdMob SDK and real ad units separately. No ads currently run, so never claim an actual paid ad-free upgrade.
- For backend enforcement, update `premium-access` to require verified Premium for the `voice` and `barcode` feature flags at launch. Client-only gating is insufficient. For production, use an authenticated server boundary / usage policy so that local bypass does not grant a paid entitlement.
- Keep photo limits in the server's atomic quota reservation and refund workflow. Handle subscription expiration and grace periods.
- Set exact monthly and annual prices only from live Google Play Billing, not hardcoded copy.
- Ensure Play data safety, privacy and consent disclosures for camera, microphone, barcode, analytics and ads before launch.

The comparison screen shows the target packaging with an explicit development-stage disclaimer.
