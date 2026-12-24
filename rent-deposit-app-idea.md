# App idea: rent deposit proof (India)

Date: 2026-12-24
Status: idea only, not yet tested with real users

## The problem

A tenant pays a big deposit for a flat or PG. When they leave, the owner says something is damaged and cuts the money. The tenant has no proof of how the room looked on the first day, and the owner has no proof either if the damage is real.

## The idea

An Android app where the tenant and the owner both agree on the room's condition and the deposit amount on move-in day, and both get reminders when it is time to return the deposit.

## How it works

1. On move-in day, the tenant takes photos of each room and enters the deposit amount and the move-out date.
2. The owner gets a WhatsApp link, checks the photos and taps "I agree". The owner does not install anything.
3. Before move-out, both the tenant and the owner get reminders.
4. On move-out day, the tenant takes the same photos again.
5. The app makes a PDF with the before and after photos, the deposit, any agreed cuts and the amount to return.
6. When the money is paid, both sides mark it as returned.

## Who it is for

- **Tenants** who want proof so they get their deposit back.
- **PG owners and brokers** who manage many rooms and want fewer fights.

## Other apps

This comes from a quick search of store listings. None of the apps were tested.

| App | What it does | What seems to be missing |
|---|---|---|
| [MoveProof](https://play.google.com/store/apps/details?id=com.moveproof) | Locked move-in photos with date and time, before/after view, report | No clear owner agreement step |
| [HandProof](https://play.google.com/store/apps/details?id=app.handproof) | Photos with date and time, report, move-out checklist | No clear owner agreement step |
| [PG Manager](https://play.google.com/store/apps/details?id=com.pgmanager) | PG management, including a deposit report | Made for PG operators, not tenants |

**What would make ours different:** both sides agree, the owner needs no install, both get reminders, and it is made for India.

## First version

Build only this:

- Sign in with a phone number
- Add a room, deposit amount and dates
- Take photos, saved with date and time
- Share a link on WhatsApp for the owner to agree
- Reminders to both sides
- PDF report

Leave for later: online payments, chat, rent tracking, iPhone app, AI damage check.

## How it can earn

These prices are guesses, to be tested with real people.

| Customer | Price |
|---|---|
| Tenant | First room free, then about ₹99 for the full PDF |
| PG owner or broker | About ₹299 a month for many rooms |

Owners and brokers are probably the better income, because a tenant moves only once in a while.

## Risks

- **Owners may refuse to agree.** The app should still be useful with only the tenant's photos.
- **Tenants use it rarely.** This is why PG owners and brokers matter.
- **Messages cost money.** Automatic SMS and WhatsApp messages are usually paid. Check the cost and the India rules before setting prices.
- **Private data.** Photos of homes and phone numbers must be stored safely, with a way to delete them.
- **Legal value.** Do not promise that the PDF will win a legal case. Ask a lawyer first.
- **Easy to copy.** Another app could add the same features.

## Before publishing on the Play Store

- [ ] Open a developer account (about $25, one time; check the fee on Google's site)
- [ ] For a new personal account, run a closed test with at least [12 testers for 14 days in a row](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)
- [ ] Fill in the [financial features declaration](https://support.google.com/googleplay/android-developer/answer/13849271?hl=en), which every app needs
- [ ] Write a privacy policy
- [ ] Check Google's payment rules for selling the PDF and the monthly plan

## Do this first

Talk to 10 tenants and 5 PG owners before building anything. Ask:

1. Did you ever have a fight over a deposit? What happened?
2. What proof did you have?
3. Tenant: would you pay ₹99 for a proof report?
4. Owner: would you pay ₹299 a month to manage this for all your rooms?
5. Owner: would you tap "I agree" on a link a tenant sends you?

**Build it if** at least 5 of the 15 say they would pay, and most owners say they would tap "I agree". If not, change the idea.
