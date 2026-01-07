Option Explicit
Dim args, fso, shell, zipFile, extractDir
Dim absZip, absDest, filesInZip, outFolder

Set args = WScript.Arguments
If args.Count < 2 Then
    WScript.Echo "Usage: unzip.vbs [zipfile] [destdir]"
    WScript.Quit 1
End If

zipFile = args(0)
extractDir = args(1)

Set fso = CreateObject("Scripting.FileSystemObject")
Set shell = CreateObject("Shell.Application")

If Not fso.FileExists(zipFile) Then
    WScript.Echo "Error: Zip file not found: " & zipFile
    WScript.Quit 1
End If

If Not fso.FolderExists(extractDir) Then
    fso.CreateFolder(extractDir)
End If

' Get Absolute Paths (Critical for Shell.Application)
absZip = fso.GetAbsolutePathName(zipFile)
absDest = fso.GetAbsolutePathName(extractDir)

WScript.Echo "Extracting: " & absZip
WScript.Echo "To: " & absDest

Set filesInZip = shell.NameSpace(absZip).Items
Set outFolder = shell.NameSpace(absDest)

If outFolder Is Nothing Then
    WScript.Echo "Error: Destination folder invalid."
    WScript.Quit 1
End If

' Copy with "Yes to All" (16) and "No UI" (4)
outFolder.CopyHere filesInZip, 20
WScript.Echo "Done."
