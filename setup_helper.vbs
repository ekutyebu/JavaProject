' setup_helper.vbs - Legacy Windows Downloader & Unzipper

Option Explicit
Dim args, action, url, dest, zipFile, extractDir

Set args = WScript.Arguments
If args.Count < 2 Then
    WScript.Echo "Usage: setup_helper.vbs [download|unzip] [args...]"
    WScript.Quit 1
End If

action = args(0)

If action = "download" Then
    url = args(1)
    dest = args(2)
    DownloadFile url, dest
ElseIf action = "unzip" Then
    zipFile = args(1)
    extractDir = args(2)
    UnzipFile zipFile, extractDir
End If

Sub DownloadFile(strUrl, strFile)
    Dim http, stream
    Set http = CreateObject("MSXML2.XMLHTTP")
    http.Open "GET", strUrl, False
    http.Send
    
    If http.Status = 200 Then
        Set stream = CreateObject("ADODB.Stream")
        stream.Open
        stream.Type = 1 ' Binary
        stream.Write http.ResponseBody
        stream.Position = 0
        stream.SaveToFile strFile, 2 ' Overwrite
        stream.Close
        WScript.Echo "Download complete: " & strFile
    Else
        WScript.Echo "Download failed. HTTP Status: " & http.Status
        WScript.Quit 1
    End If
End Sub

Sub UnzipFile(strZipFile, strExtractDir)
    Dim fso, shell, filesInZip, outFolder
    Set fso = CreateObject("Scripting.FileSystemObject")
    Set shell = CreateObject("Shell.Application")
    
    If Not fso.FolderExists(strExtractDir) Then
        fso.CreateFolder(strExtractDir)
    End If
    
    ' Shell.Application requires absolute paths
    Dim absZip, absDest
    absZip = fso.GetAbsolutePathName(strZipFile)
    absDest = fso.GetAbsolutePathName(strExtractDir)
    
    Set filesInZip = shell.NameSpace(absZip).Items
    Set outFolder = shell.NameSpace(absDest)
    
    If outFolder Is Nothing Then
        WScript.Echo "Error: Destination folder invalid."
        WScript.Quit 1
    End If
    
    outFolder.CopyHere filesInZip, 16 ' 16 = Respond "Yes" to all
    WScript.Echo "Extraction complete."
End Sub
