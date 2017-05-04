### Site_cdf pojo to location pojo

- locationId  : Concatenate Site. (IntlLocNo1 + IntLocNo2 + IntlLocNoInd)
- locationName  : Site.Contacts.SupplierName 
- locationDescription : (same as location Name)
- locationType:  (If ( value.Site.SiteCat {  A = Store, B = Warehouse } )
- currencyCode: Site.Pos.POSCurrency
- locationOpeningDate : Site.OpeningDate
- locationClosingDate : Site.ClosingDate
- locationStatus: 
```
(if (value)Site.Layout.BlockingReason 
                   {
                   01 -> Creation in Progress
                   02 -> Open for Delivery
                   03 -> Stock Management Applications Live
                   04 -> Temporary Closure
                   05 -> Site Closing
                    }
                    )
```
