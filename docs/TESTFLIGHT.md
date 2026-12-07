# Send Apple app betas through TestFlight

Stefan Bayne · December 6, 2026

Use TestFlight to share a beta of any of your Apple apps. Each app uses its own App Store Connect record, builds, and tester groups. The app can stay in **Prepare for Submission** while people test it. TestFlight invitations install through Apple and require no device UDID registration. [Apple’s TestFlight overview](https://developer.apple.com/help/app-store-connect/test-a-beta-version/testflight-overview/)

## Choose who gets the build

| Who is testing | Use | What to expect |
| --- | --- | --- |
| You or teammates who already have access to the app in App Store Connect | **Internal Testing** | Up to 100 eligible internal testers. A processed, eligible build can go directly to the internal group. |
| Friends or other testers outside App Store Connect | **External Testing** | Up to 10,000 external testers per app. Invite by email for a closed beta. The first external build requires TestFlight App Review. |
| A wider group you intend to let join | **External Testing** with a public link | Set a tester limit and, if useful, device or OS criteria. Anyone who gets the link can try to join within those limits. |

[Internal testers](https://developer.apple.com/help/app-store-connect/test-a-beta-version/add-internal-testers/) · [External testers](https://developer.apple.com/help/app-store-connect/test-a-beta-version/invite-external-testers/)

## Prepare one build

1. Open **Apps** in App Store Connect and select the app. Match the platform, bundle ID, and Apple team to Xcode. Create the app record if this is its first upload.
2. Check **TestFlight → Builds** for the intended version and build. If the correct build already exists, use it. Otherwise, choose an unused build number, archive a Release build, and upload with App Store distribution signing from Xcode Organizer. Choose an upload eligible for external testing if friends might receive it. **TestFlight Internal Only** builds can go to internal groups only.
3. Wait for Apple to process the upload. Open the build and clear any export-compliance or processing issue that applies. Verify the exact build number and platform before adding it to a group.
4. Write a short **What to Test** note. Give testers a starting point, one flow to finish, and feedback to send. For a game, ask them to start on Easy, play through a run, and retry. Ask where movement or controls felt awkward, and have them include their device, OS, and build number.

[Create an app record](https://developer.apple.com/help/app-store-connect/create-an-app-record/add-a-new-app/) · [Upload builds](https://developer.apple.com/help/app-store-connect/manage-builds/upload-builds/) · [Build statuses](https://developer.apple.com/help/app-store-connect/test-a-beta-version/view-build-status-and-metrics/)

## Send it to yourself or your team

1. Go to **TestFlight → Internal Testing**. Open an existing group or create one for this app. Choose manual distribution if the group should receive only builds you select.
2. Open **Add Builds**, select the exact version and build, then save. Open **Invite Testers** or **Add Testers** and select the eligible App Store Connect users you want in the group.
3. Verify the group contains the intended build and tester accounts. On the device, open Apple’s invitation and tap **View in TestFlight**, accept it, then tap **Install**. Build availability and successful installation are separate checks.

[Apple’s internal testing steps](https://developer.apple.com/help/app-store-connect/test-a-beta-version/add-internal-testers/)

## Send it to friends

1. Create an internal group for the app if none exists. Then create an **External Testing** group, such as **Friends Beta**.
2. Add an external-eligible build. Fill out **Test Information** with the beta description, tester feedback email, and the review contact and demo credentials if Apple needs them. Add **What to Test** for the build.
3. Follow Apple’s **Submit Review** or **Start Testing** action for the external group. The first external build gets a full TestFlight App Review. Later builds of the same version might need less review. If automatic notification is off, use **Notify Testers** when the build is approved.
4. Invite the intended email addresses once the build is available. Share a public link only when you want people beyond a named list to be able to join. Have one tester install from TestFlight and confirm the version and build on their device.

[Provide beta test information](https://developer.apple.com/help/app-store-connect/test-a-beta-version/provide-test-information/) · [Apple’s external testing steps](https://developer.apple.com/help/app-store-connect/test-a-beta-version/invite-external-testers/)

## Verify the handoff

| What you see | What to check |
| --- | --- |
| Build uploaded | Check whether it has processed and is assigned to the intended group. |
| Tester shows **Invited**, or the device shows **Redeem** | Check the inbox and spam folder for the invited address. Open the email on the device and use **View in TestFlight**. The invitation link works without entering a code. |
| The app is already on the phone | Open it from TestFlight and verify the build number. An earlier Xcode install can have the same version and build number. |
| A build is expired | Upload a new build and add it to the group. TestFlight builds can be tested for up to 90 days from upload. |

Test the main flow and one recovery path on the distributed copy. Record the app, platform, version, build, group, and whether the tester accepted or installed it. [Tester information and status](https://developer.apple.com/help/app-store-connect/reference/testflight/testflight-tester-information/) · [TestFlight build lifetime](https://developer.apple.com/testflight/)
